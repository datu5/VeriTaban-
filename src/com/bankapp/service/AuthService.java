package com.bankapp.service;

import com.bankapp.dao.UserDao;
import com.bankapp.model.Role;
import com.bankapp.model.User;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.sql.SQLException;
import java.util.HexFormat;
import java.util.List;

public class AuthService {
    private final UserDao userDao;

    public AuthService(UserDao userDao) {
        this.userDao = userDao;
    }

    public User login(String identifier, String plainPassword) throws SQLException {
        if (identifier == null || identifier.isBlank() || plainPassword == null || plainPassword.isEmpty()) {
            throw new IllegalArgumentException("Kullanici bilgisi ve sifre zorunludur.");
        }
        User user = userDao.findByPhoneOrEmail(identifier.trim())
                .orElseThrow(() -> new IllegalArgumentException("Kullanici bulunamadi veya pasif."));

        if (!sha256(plainPassword).equals(user.getPasswordHash())) {
            throw new IllegalArgumentException("Hatali sifre.");
        }
        return user;
    }

    public long registerCustomer(String fullName, String phone, String email, String plainPassword) throws SQLException {
        User u = new User();
        u.setFullName(fullName.trim());
        u.setPhone(phone.trim());
        u.setEmail(email.trim());
        u.setPasswordHash(sha256(plainPassword));
        u.setRole(Role.CUSTOMER);
        u.setActive(true);
        return userDao.insert(u);
    }

    public List<User> searchUsers(User actor, String keyword) throws SQLException {
        requireAdmin(actor);
        return userDao.searchUsers(keyword == null ? "" : keyword);
    }

    public void setUserActive(User actor, long userId, boolean active) throws SQLException {
        requireAdmin(actor);
        userDao.updateActive(userId, active);
    }

    private void requireAdmin(User actor) {
        if (actor == null || actor.getRole() != Role.ADMIN) {
            throw new SecurityException("Bu islem sadece banka yoneticisi icindir.");
        }
    }

    public static String sha256(String raw) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] digest = md.digest(raw.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(digest);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }
}