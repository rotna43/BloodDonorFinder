package com.bloodfinder.model;

import com.bloodfinder.enums.BloodGroup;
import java.time.LocalDate;

public class Donor {
    private int id;
    private String username;
    private String name;
    private BloodGroup bloodGroup;
    private LocalDate lastDonationDate;
    private double latitude;
    private double longitude;
    private String contactInfo;

    public Donor() {}

    public Donor(int id, String username, String name, BloodGroup bloodGroup, LocalDate lastDonationDate, double latitude, double longitude, String contactInfo) {
        this.id = id;
        this.username = username;
        this.name = name;
        this.bloodGroup = bloodGroup;
        this.lastDonationDate = lastDonationDate;
        this.latitude = latitude;
        this.longitude = longitude;
        this.contactInfo = contactInfo;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public BloodGroup getBloodGroup() {
        return bloodGroup;
    }

    public void setBloodGroup(BloodGroup bloodGroup) {
        this.bloodGroup = bloodGroup;
    }

    public LocalDate getLastDonationDate() {
        return lastDonationDate;
    }

    public void setLastDonationDate(LocalDate lastDonationDate) {
        this.lastDonationDate = lastDonationDate;
    }

    public double getLatitude() {
        return latitude;
    }

    public void setLatitude(double latitude) {
        this.latitude = latitude;
    }

    public double getLongitude() {
        return longitude;
    }

    public void setLongitude(double longitude) {
        this.longitude = longitude;
    }

    public String getContactInfo() {
        return contactInfo;
    }

    public void setContactInfo(String contactInfo) {
        this.contactInfo = contactInfo;
    }
}
