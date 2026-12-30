package com.bankapp.dao;

import com.bankapp.config.DbConfig;
import com.bankapp.model.*;

import java.math.BigDecimal;
import java.sql.*;
import java.util.*;

public class TransactionAndRequestDao {

    public void callTransferProcedure(long sourceAccountId, long targetAccountId, BigDecimal amount, String desc) throws SQLException {
        String call = "CALL sp_transfer_funds(?, ?, ?, ?)";
        try (Connection c = DbConfig.getConnection();
             CallableStatement cs = c.prepareCall(call)) {
            cs.setLong(1, sourceAccountId);
            cs.setLong(2, targetAccountId);
            cs.setBigDecimal(3, amount);
            cs.setString(4, desc);
            cs.execute();
        }
    }

    public void callServicePaymentProcedure(long sourceAccountId, long providerId, TxType type, BigDecimal amount, String subscriberOrPhone) throws SQLException {
        String call = "CALL sp_pay_service(?, ?, ?, ?, ?)";
        try (Connection c = DbConfig.getConnection();
             CallableStatement cs = c.prepareCall(call)) {
            cs.setLong(1, sourceAccountId);
            cs.setLong(2, providerId);
            cs.setString(3, type.name());
            cs.setBigDecimal(4, amount);
            cs.setString(5, subscriberOrPhone);
            cs.execute();
        }
    }

    public List<TransactionRecord> listByAccountId(long accountId) throws SQLException {
        String sql = """
            SELECT * FROM transactions
            WHERE source_account_id = ? OR target_account_id = ?
            ORDER BY created_at DESC
            """;
        List<TransactionRecord> list = new ArrayList<>();
        try (Connection c = DbConfig.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setLong(1, accountId);
            ps.setLong(2, accountId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    TransactionRecord tr = new TransactionRecord();
                    tr.setId(rs.getLong("id"));
                    long src = rs.getLong("source_account_id");
                    tr.setSourceAccountId(rs.wasNull() ? null : src);
                    long dst = rs.getLong("target_account_id");
                    tr.setTargetAccountId(rs.wasNull() ? null : dst);
                    long prov = rs.getLong("provider_id");
                    tr.setProviderId(rs.wasNull() ? null : prov);
                    tr.setType(TxType.valueOf(rs.getString("tx_type")));
                    tr.setAmount(rs.getBigDecimal("amount"));
                    tr.setDescription(rs.getString("description"));
                    Timestamp ts = rs.getTimestamp("created_at");
                    if (ts != null) tr.setCreatedAt(ts.toLocalDateTime());
                    list.add(tr);
                }
            }
        }
        return list;
    }

    public Map<String, BigDecimal> reportPaymentDistributionByCategory() throws SQLException {
        String sql = """
            SELECT sp.category, COALESCE(SUM(t.amount), 0) AS total_amount
            FROM transactions t
            JOIN service_providers sp ON sp.id = t.provider_id
            WHERE t.tx_type IN ('BILL', 'TOPUP')
            GROUP BY sp.category
            ORDER BY total_amount DESC
            """;
        Map<String, BigDecimal> map = new LinkedHashMap<>();
        try (Connection c = DbConfig.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                map.put(rs.getString("category"), rs.getBigDecimal("total_amount"));
            }
        }
        return map;
    }

    public long createLoanRequest(LoanRequest lr) throws SQLException {
        String sql = "INSERT INTO loan_requests (user_id, target_account_id, amount, term_months, status) VALUES (?, ?, ?, ?, 'PENDING') RETURNING id";
        try (Connection c = DbConfig.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setLong(1, lr.getUserId());
            ps.setLong(2, lr.getTargetAccountId());
            ps.setBigDecimal(3, lr.getAmount());
            ps.setInt(4, lr.getTermMonths());
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getLong(1);
            }
        }
    }

    public List<LoanRequest> listPendingLoans() throws SQLException {
        String sql = "SELECT * FROM loan_requests WHERE status = 'PENDING' ORDER BY created_at";
        List<LoanRequest> list = new ArrayList<>();
        try (Connection c = DbConfig.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                LoanRequest lr = new LoanRequest();
                lr.setId(rs.getLong("id"));
                lr.setUserId(rs.getLong("user_id"));
                lr.setTargetAccountId(rs.getLong("target_account_id"));
                lr.setAmount(rs.getBigDecimal("amount"));
                lr.setTermMonths(rs.getInt("term_months"));
                lr.setStatus(RequestStatus.valueOf(rs.getString("status")));
                long rev = rs.getLong("reviewed_by_admin_id");
                lr.setReviewedByAdminId(rs.wasNull() ? null : rev);
                Timestamp ts = rs.getTimestamp("created_at");
                if (ts != null) lr.setCreatedAt(ts.toLocalDateTime());
                list.add(lr);
            }
        }
        return list;
    }

    public void reviewLoanRequest(long requestId, long adminId, RequestStatus decision) throws SQLException {
        String sql = "UPDATE loan_requests SET status = ?, reviewed_by_admin_id = ? WHERE id = ?";
        try (Connection c = DbConfig.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, decision.name());
            ps.setLong(2, adminId);
            ps.setLong(3, requestId);
            ps.executeUpdate();
        }
    }

    public long createCardLimitRequest(CardLimitRequest req) throws SQLException {
        String sql = "INSERT INTO card_limit_requests (card_id, requested_limit, status) VALUES (?, ?, 'PENDING') RETURNING id";
        try (Connection c = DbConfig.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setLong(1, req.getCardId());
            ps.setBigDecimal(2, req.getRequestedLimit());
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getLong(1);
            }
        }
    }

    public List<CardLimitRequest> listPendingCardLimitRequests() throws SQLException {
        String sql = "SELECT * FROM card_limit_requests WHERE status = 'PENDING' ORDER BY created_at";
        List<CardLimitRequest> list = new ArrayList<>();
        try (Connection c = DbConfig.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                CardLimitRequest r = new CardLimitRequest();
                r.setId(rs.getLong("id"));
                r.setCardId(rs.getLong("card_id"));
                r.setRequestedLimit(rs.getBigDecimal("requested_limit"));
                r.setStatus(RequestStatus.valueOf(rs.getString("status")));
                long rev = rs.getLong("reviewed_by_admin_id");
                r.setReviewedByAdminId(rs.wasNull() ? null : rev);
                Timestamp ts = rs.getTimestamp("created_at");
                if (ts != null) r.setCreatedAt(ts.toLocalDateTime());
                list.add(r);
            }
        }
        return list;
    }

    public void reviewCardLimitRequest(long requestId, long adminId, RequestStatus decision) throws SQLException {
        String sql = "UPDATE card_limit_requests SET status = ?, reviewed_by_admin_id = ? WHERE id = ?";
        try (Connection c = DbConfig.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, decision.name());
            ps.setLong(2, adminId);
            ps.setLong(3, requestId);
            ps.executeUpdate();
        }
    }
}