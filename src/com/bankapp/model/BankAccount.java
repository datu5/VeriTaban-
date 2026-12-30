package com.bankapp.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class BankAccount {
    private long id;
    private long userId;
    private String accountNumber;
    private String title;
    private String currency; // TRY, USD, EUR
    private BigDecimal balance;
    private AccountStatus status;
    private LocalDateTime createdAt;

    public BankAccount() {}

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }

    public long getUserId() { return userId; }
    public void setUserId(long userId) { this.userId = userId; }

    public String getAccountNumber() { return accountNumber; }
    public void setAccountNumber(String accountNumber) { this.accountNumber = accountNumber; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getCurrency() { return currency; }
    public void setCurrency(String currency) { this.currency = currency; }

    public BigDecimal getBalance() { return balance; }
    public void setBalance(BigDecimal balance) { this.balance = balance; }

    public AccountStatus getStatus() { return status; }
    public void setStatus(AccountStatus status) { this.status = status; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    @Override
    public String toString() {
        String accNo = getAccountNumber() != null ? getAccountNumber() : "";
        String bal = getBalance() != null ? getBalance().toPlainString() : "0.00";
        String curr = getCurrency() != null ? getCurrency() : "";
        return getTitle() + " (" + accNo + " — " + bal + " " + curr + ")";
    }
}