package com.example.myapplication.models;

public class Category {
    private int id;
    private String name;
    private String description;
    private String iconName;
    private int serviceCount;

    public Category() {}

    public Category(int id, String name, String description, String iconName, int serviceCount) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.iconName = iconName;
        this.serviceCount = serviceCount;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getIconName() { return iconName; }
    public void setIconName(String iconName) { this.iconName = iconName; }

    public int getServiceCount() { return serviceCount; }
    public void setServiceCount(int serviceCount) { this.serviceCount = serviceCount; }
}
