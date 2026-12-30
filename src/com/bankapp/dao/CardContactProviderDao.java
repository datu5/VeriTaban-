package com.bankapp.dao;

import com.bankapp.config.DbConfig;
import com.bankapp.model.FavoriteContact;
import com.bankapp.model.ServiceProvider;
import com.bankapp.model.VirtualCard;

import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class CardContactProviderDao {

    // --- Virtual Cards ---
    public List<VirtualCard> listCardsByAccount(long accountId) throws SQLException {
        String sql = "SELECT * FROM virtual_cards WHERE account_id = ? ORDER BY id";
        List<VirtualCard> list = new ArrayList<>();
        try (Connection c = DbConfig.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setLong(1, accountId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    VirtualCard vc = new VirtualCard();
                    vc.setId(rs.getLong("id"));
                    vc.setAccountId(rs.getLong("account_id"));
                    vc.setCardName(rs.getString("card_name"));
                    vc.setMaskedNumber(rs.getString("masked_number"));
                    vc.setSpendingLimit(rs.getBigDecimal("spending_limit"));
                    vc.setActive(rs.getBoolean("active"));
                    Timestamp ts = rs.getTimestamp("created_at");
                    if (ts != null) vc.setCreatedAt(ts.toLocalDateTime());
                    list.add(vc);
                }
            }
        }
        return list;
    }

    public long insertCard(VirtualCard vc) throws SQLException {
        String sql = "INSERT INTO virtual_cards (account_id, card_name, masked_number, spending_limit, active) VALUES (?, ?, ?, ?, ?) RETURNING id";
        try (Connection c = DbConfig.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setLong(1, vc.getAccountId());
            ps.setString(2, vc.getCardName());
            ps.setString(3, vc.getMaskedNumber());
            ps.setBigDecimal(4, vc.getSpendingLimit());
            ps.setBoolean(5, vc.isActive());
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getLong(1);
            }
        }
    }

    public boolean updateCardLimit(long cardId, BigDecimal newLimit) throws SQLException {
        String sql = "UPDATE virtual_cards SET spending_limit = ? WHERE id = ?";
        try (Connection c = DbConfig.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setBigDecimal(1, newLimit);
            ps.setLong(2, cardId);
            return ps.executeUpdate() > 0;
        }
    }

    // --- Favorite Contacts (CRUD + Search) ---
    public List<FavoriteContact> listContacts(long userId, String search) throws SQLException {
        String sql = """
            SELECT * FROM favorite_contacts
            WHERE owner_user_id = ?
              AND (? = '' OR LOWER(alias) LIKE ? OR target_phone LIKE ? OR target_account_number LIKE ?)
            ORDER BY alias
            """;
        String q = "%" + (search == null ? "" : search.trim().toLowerCase()) + "%";
        List<FavoriteContact> list = new ArrayList<>();
        try (Connection c = DbConfig.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setLong(1, userId);
            ps.setString(2, q.equals("%%") ? "" : q);
            ps.setString(3, q);
            ps.setString(4, q);
            ps.setString(5, q);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    FavoriteContact fc = new FavoriteContact();
                    fc.setId(rs.getLong("id"));
                    fc.setOwnerUserId(rs.getLong("owner_user_id"));
                    fc.setAlias(rs.getString("alias"));
                    fc.setTargetPhone(rs.getString("target_phone"));
                    fc.setTargetAccountNumber(rs.getString("target_account_number"));
                    list.add(fc);
                }
            }
        }
        return list;
    }

    public long insertContact(FavoriteContact fc) throws SQLException {
        String sql = "INSERT INTO favorite_contacts (owner_user_id, alias, target_phone, target_account_number) VALUES (?, ?, ?, ?) RETURNING id";
        try (Connection c = DbConfig.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setLong(1, fc.getOwnerUserId());
            ps.setString(2, fc.getAlias());
            ps.setString(3, fc.getTargetPhone());
            ps.setString(4, fc.getTargetAccountNumber());
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getLong(1);
            }
        }
    }

    public boolean updateContact(FavoriteContact fc) throws SQLException {
        String sql = "UPDATE favorite_contacts SET alias = ?, target_phone = ?, target_account_number = ? WHERE id = ? AND owner_user_id = ?";
        try (Connection c = DbConfig.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, fc.getAlias());
            ps.setString(2, fc.getTargetPhone());
            ps.setString(3, fc.getTargetAccountNumber());
            ps.setLong(4, fc.getId());
            ps.setLong(5, fc.getOwnerUserId());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean deleteContact(long id, long userId) throws SQLException {
        String sql = "DELETE FROM favorite_contacts WHERE id = ? AND owner_user_id = ?";
        try (Connection c = DbConfig.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setLong(1, id);
            ps.setLong(2, userId);
            return ps.executeUpdate() > 0;
        }
    }

    // --- Service Providers (Admin CRUD) ---
    public List<ServiceProvider> listProviders(String categoryFilter) throws SQLException {
        boolean hasCat = categoryFilter != null && !categoryFilter.isBlank() && !"ALL".equalsIgnoreCase(categoryFilter);
        String sql = hasCat
                ? "SELECT * FROM service_providers WHERE category = ? ORDER BY name"
                : "SELECT * FROM service_providers ORDER BY category, name";
        List<ServiceProvider> list = new ArrayList<>();
        try (Connection c = DbConfig.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            if (hasCat) ps.setString(1, categoryFilter);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    ServiceProvider sp = new ServiceProvider();
                    sp.setId(rs.getLong("id"));
                    sp.setName(rs.getString("name"));
                    sp.setCategory(rs.getString("category"));
                    sp.setActive(rs.getBoolean("active"));
                    list.add(sp);
                }
            }
        }
        return list;
    }

    public long insertProvider(ServiceProvider sp) throws SQLException {
        String sql = "INSERT INTO service_providers (name, category, active) VALUES (?, ?, ?) RETURNING id";
        try (Connection c = DbConfig.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, sp.getName());
            ps.setString(2, sp.getCategory());
            ps.setBoolean(3, sp.isActive());
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getLong(1);
            }
        }
    }

    public boolean updateProvider(ServiceProvider sp) throws SQLException {
        String sql = "UPDATE service_providers SET name = ?, category = ?, active = ? WHERE id = ?";
        try (Connection c = DbConfig.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, sp.getName());
            ps.setString(2, sp.getCategory());
            ps.setBoolean(3, sp.isActive());
            ps.setLong(4, sp.getId());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean deleteProvider(long id) throws SQLException {
        String sql = "DELETE FROM service_providers WHERE id = ?";
        try (Connection c = DbConfig.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setLong(1, id);
            return ps.executeUpdate() > 0;
        }
    }
}