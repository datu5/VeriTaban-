package com.bankapp.controller;

import com.bankapp.dao.AccountDao;
import com.bankapp.dao.CardContactProviderDao;
import com.bankapp.dao.TransactionAndRequestDao;
import com.bankapp.dao.UserDao;
import com.bankapp.model.User;
import com.bankapp.service.AuthService;
import com.bankapp.service.BankingService;

public class AppContext {
    public final AuthService authService;
    public final BankingService bankingService;
    private User currentUser;

    public AppContext() {
        UserDao userDao = new UserDao();
        AccountDao accountDao = new AccountDao();
        CardContactProviderDao auxDao = new CardContactProviderDao();
        TransactionAndRequestDao txDao = new TransactionAndRequestDao();

        this.authService = new AuthService(userDao);
        this.bankingService = new BankingService(accountDao, auxDao, txDao);
    }

    public User getCurrentUser() { return currentUser; }
    public void setCurrentUser(User currentUser) { this.currentUser = currentUser; }
}