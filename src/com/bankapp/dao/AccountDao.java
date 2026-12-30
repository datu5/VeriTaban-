package com.bankapp.dao;

import com.bankapp.config.DbConfig;
import com.bankapp.model.AccountStatus;
import com.bankapp.model.BankAccount;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class AccountDao {

    public List<BankAccount> findByUserId(long userId) throws SQLException {
        String sql = "SELECT * FROM bank_accounts WHERE user_id = ? ORDER BY id";
        List<BankAccount> list = new ArrayList<>();
        try (Connection c = DbConfig.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setLong(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapRow(rs));
            }
        }
        return list;
    }

    public Optional<BankAccount> findByAccountNumber(String accNo) throws SQLException {
        String sql = "SELECT * FROM bank_accounts WHERE account_number = ?";
        try (Connection c = DbConfig.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, accNo);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapRow(rs)) : Optional.empty();
            }
        }
    }

    public Optional<BankAccount> findByUserPhone(String phone) throws SQLException {
        String sql = """
            SELECT a.* FROM bank_accounts a
            JOIN users u ON u.id = a.user_id
            WHERE u.phone = ? AND a.status = 'ACTIVE'
            ORDER BY a.id LIMIT 1
            """;
        try (Connection c = DbConfig.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, phone);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapRow(rs)) : Optional.empty();
            }
        }
    }

    public long insert(BankAccount a) throws SQLException {
        String sql = """
            INSERT INTO bank_accounts (user_id, account_number, title, currency, balance, status)
            VALUES (?, ?, ?, ?, ?, ?) RETURNING id
            """;
        try (Connection c = DbConfig.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setLong(1, a.getUserId());
            ps.setString(2, a.getAccountNumber());
            ps.setString(3, a.getTitle());
            ps.setString(4, a.getCurrency());
            ps.setBigDecimal(5, a.getBalance());
            ps.setString(6, a.getStatus().name());
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getLong(1);
            }
        }
    }

    public boolean updateStatus(long accountId, AccountStatus status) throws SQLException {
        String sql = "UPDATE bank_accounts SET status = ? WHERE id = ?";
        try (Connection c = DbConfig.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, status.name());
            ps.setLong(2, accountId);
            return ps.executeUpdate() > 0;
        }
    }

    private BankAccount mapRow(ResultSet rs) throws SQLException {
        BankAccount a = new BankAccount();
        a.setId(rs.getLong("id"));
        a.setUserId(rs.getLong("user_id"));
        a.setAccountNumber(rs.getString("account_number"));
        a.setTitle(rs.getString("title"));
        a.setCurrency(rs.getString("currency"));
        a.setBalance(rs.getBigDecimal("balance"));
        a.setStatus(AccountStatus.valueOf(rs.getString("status")));
        Timestamp ts = rs.getTimestamp("created_at");
        if (ts != null) a.setCreatedAt(ts.toLocalDateTime());
        return a;
    }
}