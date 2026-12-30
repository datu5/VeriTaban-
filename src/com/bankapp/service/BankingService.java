package com.bankapp.service;

import com.bankapp.dao.AccountDao;
import com.bankapp.dao.CardContactProviderDao;
import com.bankapp.dao.TransactionAndRequestDao;
import com.bankapp.model.*;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;

public class BankingService {
    private final AccountDao accountDao;
    private final CardContactProviderDao auxDao;
    private final TransactionAndRequestDao txDao;

    public BankingService(AccountDao accountDao, CardContactProviderDao auxDao, TransactionAndRequestDao txDao) {
        this.accountDao = accountDao;
        this.auxDao = auxDao;
        this.txDao = txDao;
    }

    public long openAccount(User user, String title, String currency) throws SQLException {
        BankAccount a = new BankAccount();
        a.setUserId(user.getId());
        a.setTitle(title.trim());
        a.setCurrency(currency);
        a.setBalance(BigDecimal.ZERO);
        a.setStatus(AccountStatus.ACTIVE);
        a.setAccountNumber(generateAccountNumber());
        return accountDao.insert(a);
    }

    public List<BankAccount> getUserAccounts(long userId) throws SQLException {
        return accountDao.findByUserId(userId);
    }

    public long createVirtualCard(long accountId, String cardName, BigDecimal limit) throws SQLException {
        validatePositive(limit, "Kart limiti");
        VirtualCard vc = new VirtualCard();
        vc.setAccountId(accountId);
        vc.setCardName(cardName.trim());
        vc.setSpendingLimit(limit);
        vc.setActive(true);
        int last4 = ThreadLocalRandom.current().nextInt(1000, 9999);
        vc.setMaskedNumber("4532 •••• •••• " + last4);
        return auxDao.insertCard(vc);
    }

    public List<VirtualCard> getCards(long accountId) throws SQLException {
        return auxDao.listCardsByAccount(accountId);
    }

    public void instantTransfer(long sourceAccountId, String phoneOrAccountNo, BigDecimal amount, String description) throws SQLException {
        validatePositive(amount, "Transfer tutari");
        BankAccount target = phoneOrAccountNo.trim().startsWith("TR") || phoneOrAccountNo.trim().startsWith("MB")
                ? accountDao.findByAccountNumber(phoneOrAccountNo.trim())
                  .orElseThrow(() -> new IllegalArgumentException("Hedef hesap bulunamadi."))
                : accountDao.findByUserPhone(phoneOrAccountNo.trim())
                  .orElseThrow(() -> new IllegalArgumentException("Bu telefona bagli aktif hesap bulunamadi."));

        if (target.getId() == sourceAccountId) {
            throw new IllegalArgumentException("Ayni hesaba transfer yapilamaz.");
        }
        txDao.callTransferProcedure(sourceAccountId, target.getId(), amount, description);
    }

    public void payService(long sourceAccountId, long providerId, TxType type, BigDecimal amount, String subscriberOrPhone) throws SQLException {
        validatePositive(amount, "Odeme tutari");
        if (type != TxType.BILL && type != TxType.TOPUP) {
            throw new IllegalArgumentException("Gecersiz odeme tipi.");
        }
        txDao.callServicePaymentProcedure(sourceAccountId, providerId, type, amount, subscriberOrPhone);
    }

    public long submitLoanRequest(User user, long accountId, BigDecimal amount, int termMonths) throws SQLException {
        validatePositive(amount, "Kredi tutari");
        if (termMonths < 3 || termMonths > 60) {
            throw new IllegalArgumentException("Vade 3 ile 60 ay arasinda olmalidir.");
        }
        LoanRequest lr = new LoanRequest();
        lr.setUserId(user.getId());
        lr.setTargetAccountId(accountId);
        lr.setAmount(amount);
        lr.setTermMonths(termMonths);
        return txDao.createLoanRequest(lr);
    }

    public long submitCardLimitRequest(long cardId, BigDecimal requestedLimit) throws SQLException {
        validatePositive(requestedLimit, "Talep edilen limit");
        CardLimitRequest req = new CardLimitRequest();
        req.setCardId(cardId);
        req.setRequestedLimit(requestedLimit);
        return txDao.createCardLimitRequest(req);
    }

    public void reviewLoan(User admin, long requestId, RequestStatus decision) throws SQLException {
        requireAdmin(admin);
        txDao.reviewLoanRequest(requestId, admin.getId(), decision);
    }

    public void reviewCardLimit(User admin, long requestId, RequestStatus decision) throws SQLException {
        requireAdmin(admin);
        txDao.reviewCardLimitRequest(requestId, admin.getId(), decision);
    }

    public List<LoanRequest> getPendingLoans() throws SQLException {
        return txDao.listPendingLoans();
    }

    public List<CardLimitRequest> getPendingCardLimitRequests() throws SQLException {
        return txDao.listPendingCardLimitRequests();
    }

    public List<TransactionRecord> getAccountHistory(long accountId) throws SQLException {
        return txDao.listByAccountId(accountId);
    }

    public Map<String, BigDecimal> getPaymentDistributionByCategory() throws SQLException {
        return txDao.reportPaymentDistributionByCategory();
    }

    public List<FavoriteContact> listContacts(long userId, String search) throws SQLException {
        return auxDao.listContacts(userId, search);
    }

    public long addContact(FavoriteContact fc) throws SQLException {
        return auxDao.insertContact(fc);
    }

    public boolean updateContact(FavoriteContact fc) throws SQLException {
        return auxDao.updateContact(fc);
    }

    public boolean deleteContact(long id, long userId) throws SQLException {
        return auxDao.deleteContact(id, userId);
    }

    public List<ServiceProvider> listProviders(String category) throws SQLException {
        return auxDao.listProviders(category);
    }

    public long addProvider(User admin, ServiceProvider sp) throws SQLException {
        requireAdmin(admin);
        return auxDao.insertProvider(sp);
    }

    public boolean updateProvider(User admin, ServiceProvider sp) throws SQLException {
        requireAdmin(admin);
        return auxDao.updateProvider(sp);
    }

    public boolean deleteProvider(User admin, long id) throws SQLException {
        requireAdmin(admin);
        return auxDao.deleteProvider(id);
    }

    private void validatePositive(BigDecimal val, String label) {
        if (val == null || val.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException(label + " sifirdan buyuk olmalidir.");
        }
    }

    private void requireAdmin(User actor) {
        if (actor == null || actor.getRole() != Role.ADMIN) {
            throw new SecurityException("Yetkisiz yonetici islemi.");
        }
    }

    private String generateAccountNumber() {
        long num = ThreadLocalRandom.current().nextLong(1000000000L, 9999999999L);
        return "MB" + num;
    }
}