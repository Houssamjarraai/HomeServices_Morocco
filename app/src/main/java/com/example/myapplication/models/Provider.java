package com.example.myapplication.models;

public class Provider {
    private int id;
    private int userId;
    private int categoryId;
    private String categoryName;
    private String name;
    private String email;
    private String phone;
    private String bio;
    private String city;
    private String address;
    private double hourlyRate;
    private double rating;
    private int totalReviews;
    private int totalJobs;
    private int experienceYears;
    private boolean isAvailable;

    public Provider() {}

    public Provider(int id, int userId, int categoryId, String categoryName, String name, String email, String phone, String bio, String city, String address, double hourlyRate, double rating, int totalReviews, int totalJobs, int experienceYears, boolean isAvailable) {
        this.id = id;
        this.userId = userId;
        this.categoryId = categoryId;
        this.categoryName = categoryName;
        this.name = name;
        this.email = email;
        this.phone = phone;
        this.bio = bio;
        this.city = city;
        this.address = address;
        this.hourlyRate = hourlyRate;
        this.rating = rating;
        this.totalReviews = totalReviews;
        this.totalJobs = totalJobs;
        this.experienceYears = experienceYears;
        this.isAvailable = isAvailable;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }

    public int getCategoryId() { return categoryId; }
    public void setCategoryId(int categoryId) { this.categoryId = categoryId; }

    public String getCategoryName() { return categoryName; }
    public void setCategoryName(String categoryName) { this.categoryName = categoryName; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getBio() { return bio; }
    public void setBio(String bio) { this.bio = bio; }

    public String getCity() { return city; }
    public void setCity(String city) { this.city = city; }

    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }

    public double getHourlyRate() { return hourlyRate; }
    public void setHourlyRate(double hourlyRate) { this.hourlyRate = hourlyRate; }

    public double getRating() { return rating; }
    public void setRating(double rating) { this.rating = rating; }

    public int getTotalReviews() { return totalReviews; }
    public void setTotalReviews(int totalReviews) { this.totalReviews = totalReviews; }

    public int getTotalJobs() { return totalJobs; }
    public void setTotalJobs(int totalJobs) { this.totalJobs = totalJobs; }

    public int getExperienceYears() { return experienceYears; }
    public void setExperienceYears(int experienceYears) { this.experienceYears = experienceYears; }

    public boolean isAvailable() { return isAvailable; }
    public void setAvailable(boolean available) { isAvailable = available; }
}
