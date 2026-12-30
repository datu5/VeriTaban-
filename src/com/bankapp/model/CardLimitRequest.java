package com.bankapp.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class CardLimitRequest {
    private long id;
    private long cardId;
    private BigDecimal requestedLimit;
    private RequestStatus status;
    private Long reviewedByAdminId;
    private LocalDateTime createdAt;

    public CardLimitRequest() {}

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }

    public long getCardId() { return cardId; }
    public void setCardId(long cardId) { this.cardId = cardId; }

    public BigDecimal getRequestedLimit() { return requestedLimit; }
    public void setRequestedLimit(BigDecimal requestedLimit) { this.requestedLimit = requestedLimit; }

    public RequestStatus getStatus() { return status; }
    public void setStatus(RequestStatus status) { this.status = status; }

    public Long getReviewedByAdminId() { return reviewedByAdminId; }
    public void setReviewedByAdminId(Long reviewedByAdminId) { this.reviewedByAdminId = reviewedByAdminId; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}