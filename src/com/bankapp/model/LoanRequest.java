package com.bankapp.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class LoanRequest {
    private long id;
    private long userId;
    private long targetAccountId;
    private BigDecimal amount;
    private int termMonths;
    private RequestStatus status;
    private Long reviewedByAdminId;
    private LocalDateTime createdAt;

    public LoanRequest() {}

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }

    public long getUserId() { return userId; }
    public void setUserId(long userId) { this.userId = userId; }

    public long getTargetAccountId() { return targetAccountId; }
    public void setTargetAccountId(long targetAccountId) { this.targetAccountId = targetAccountId; }

    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }

    public int getTermMonths() { return termMonths; }
    public void setTermMonths(int termMonths) { this.termMonths = termMonths; }

    public RequestStatus getStatus() { return status; }
    public void setStatus(RequestStatus status) { this.status = status; }

    public Long getReviewedByAdminId() { return reviewedByAdminId; }
    public void setReviewedByAdminId(Long reviewedByAdminId) { this.reviewedByAdminId = reviewedByAdminId; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}