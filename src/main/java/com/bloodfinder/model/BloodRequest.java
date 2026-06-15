package com.bloodfinder.model;

import com.bloodfinder.enums.BloodGroup;
import com.bloodfinder.enums.EmergencyLevel;
import com.bloodfinder.enums.RequestStatus;
import java.time.LocalDate;

public class BloodRequest {
    private int id;
    private int hospitalId;
    private String hospitalName; // Transient, helper for UI
    private BloodGroup bloodGroup;
    private int bagsRequested;
    private EmergencyLevel emergencyLevel;
    private RequestStatus status;
    private LocalDate requestDate;

    public BloodRequest() {}

    public BloodRequest(int id, int hospitalId, BloodGroup bloodGroup, int bagsRequested, EmergencyLevel emergencyLevel, RequestStatus status, LocalDate requestDate) {
        this.id = id;
        this.hospitalId = hospitalId;
        this.bloodGroup = bloodGroup;
        this.bagsRequested = bagsRequested;
        this.emergencyLevel = emergencyLevel;
        this.status = status;
        this.requestDate = requestDate;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getHospitalId() {
        return hospitalId;
    }

    public void setHospitalId(int hospitalId) {
        this.hospitalId = hospitalId;
    }

    public String getHospitalName() {
        return hospitalName;
    }

    public void setHospitalName(String hospitalName) {
        this.hospitalName = hospitalName;
    }

    public BloodGroup getBloodGroup() {
        return bloodGroup;
    }

    public void setBloodGroup(BloodGroup bloodGroup) {
        this.bloodGroup = bloodGroup;
    }

    public int getBagsRequested() {
        return bagsRequested;
    }

    public void setBagsRequested(int bagsRequested) {
        this.bagsRequested = bagsRequested;
    }

    public EmergencyLevel getEmergencyLevel() {
        return emergencyLevel;
    }

    public void setEmergencyLevel(EmergencyLevel emergencyLevel) {
        this.emergencyLevel = emergencyLevel;
    }

    public RequestStatus getStatus() {
        return status;
    }

    public void setStatus(RequestStatus status) {
        this.status = status;
    }

    public LocalDate getRequestDate() {
        return requestDate;
    }

    public void setRequestDate(LocalDate requestDate) {
        this.requestDate = requestDate;
    }
}
