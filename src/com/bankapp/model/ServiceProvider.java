package com.bankapp.model;

public class ServiceProvider {
    private long id;
    private String name;
    private String category; // ELECTRICITY, WATER, INTERNET, MOBILE_OPERATOR
    private boolean active;

    public ServiceProvider() {}

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }

    @Override
    public String toString() {
        String name = getName() != null ? getName() : "Kurum";
        String cat = getCategory() != null ? getCategory() : "";
        return cat.isEmpty() ? name : name + " (" + cat + ")";
    }
}