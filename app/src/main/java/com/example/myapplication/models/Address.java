package com.example.myapplication.models;

public class Address {
    private int id;
    private int customerId;
    private String label;
    private String fullAddress;
    private boolean isDefault;

    public Address() {}

    public Address(int id, int customerId, String label, String fullAddress, boolean isDefault) {
        this.id = id;
        this.customerId = customerId;
        this.label = label;
        this.fullAddress = fullAddress;
        this.isDefault = isDefault;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getCustomerId() { return customerId; }
    public void setCustomerId(int customerId) { this.customerId = customerId; }

    public String getLabel() { return label; }
    public void setLabel(String label) { this.label = label; }

    public String getFullAddress() { return fullAddress; }
    public void setFullAddress(String fullAddress) { this.fullAddress = fullAddress; }

    public boolean isDefault() { return isDefault; }
    public void setDefault(boolean aDefault) { isDefault = aDefault; }
}
