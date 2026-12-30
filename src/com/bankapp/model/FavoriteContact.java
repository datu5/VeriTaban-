package com.bankapp.model;

public class FavoriteContact {
    private long id;
    private long ownerUserId;
    private String alias;
    private String targetPhone;
    private String targetAccountNumber;

    public FavoriteContact() {}

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }

    public long getOwnerUserId() { return ownerUserId; }
    public void setOwnerUserId(long ownerUserId) { this.ownerUserId = ownerUserId; }

    public String getAlias() { return alias; }
    public void setAlias(String alias) { this.alias = alias; }

    public String getTargetPhone() { return targetPhone; }
    public void setTargetPhone(String targetPhone) { this.targetPhone = targetPhone; }

    public String getTargetAccountNumber() { return targetAccountNumber; }
    public void setTargetAccountNumber(String targetAccountNumber) { this.targetAccountNumber = targetAccountNumber; }

    @Override
    public String toString() {
        String alias = getAlias() != null ? getAlias() : "Kişi";
        String target = (getTargetAccountNumber() != null && !getTargetAccountNumber().isBlank())
                ? getTargetAccountNumber()
                : (getTargetPhone() != null ? getTargetPhone() : "");
        return target.isEmpty() ? alias : alias + " — " + target;
    }
}