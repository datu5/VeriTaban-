package com.bankapp.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class TransactionRecord {
    private long id;
    private Long sourceAccountId;
    private Long targetAccountId;
    private Long providerId;
    private TxType type;
    private BigDecimal amount;
    private String description;
    private LocalDateTime createdAt;

    public TransactionRecord() {}

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }

    public Long getSourceAccountId() { return sourceAccountId; }
    public void setSourceAccountId(Long sourceAccountId) { this.sourceAccountId = sourceAccountId; }

    public Long getTargetAccountId() { return targetAccountId; }
    public void setTargetAccountId(Long targetAccountId) { this.targetAccountId = targetAccountId; }

    public Long getProviderId() { return providerId; }
    public void setProviderId(Long providerId) { this.providerId = providerId; }

    public TxType getType() { return type; }
    public void setType(TxType type) { this.type = type; }

    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}