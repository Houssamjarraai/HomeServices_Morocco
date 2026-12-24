package com.example.myapplication.models;

public class Favorite {
    private int id;
    private int customerId;
    private int providerId;

    public Favorite() {}

    public Favorite(int id, int customerId, int providerId) {
        this.id = id;
        this.customerId = customerId;
        this.providerId = providerId;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getCustomerId() { return customerId; }
    public void setCustomerId(int customerId) { this.customerId = customerId; }

    public int getProviderId() { return providerId; }
    public void setProviderId(int providerId) { this.providerId = providerId; }
}
