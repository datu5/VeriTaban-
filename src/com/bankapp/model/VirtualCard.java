package com.bankapp.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class VirtualCard {
    private long id;
    private long accountId;
    private String cardName;
    private String maskedNumber;
    private BigDecimal spendingLimit;
    private boolean active;
    private LocalDateTime createdAt;

    public VirtualCard() {}

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }

    public long getAccountId() { return accountId; }
    public void setAccountId(long accountId) { this.accountId = accountId; }

    public String getCardName() { return cardName; }
    public void setCardName(String cardName) { this.cardName = cardName; }

    public String getMaskedNumber() { return maskedNumber; }
    public void setMaskedNumber(String maskedNumber) { this.maskedNumber = maskedNumber; }

    public BigDecimal getSpendingLimit() { return spendingLimit; }
    public void setSpendingLimit(BigDecimal spendingLimit) { this.spendingLimit = spendingLimit; }

    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    @Override
    public String toString() {
        String name = getCardName() != null ? getCardName() : "Kart";
        String num = getMaskedNumber() != null ? getMaskedNumber() : "";
        String lim = getSpendingLimit() != null ? getSpendingLimit().toPlainString() : "0.00";
        return name + " (" + num + " — Limit: " + lim + ")";
    }
}