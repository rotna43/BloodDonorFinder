package com.bloodfinder.service;

import com.bloodfinder.dao.BloodRequestDAO;
import com.bloodfinder.enums.RequestStatus;
import com.bloodfinder.model.BloodRequest;

import java.util.List;

public class RequestService {
    private final BloodRequestDAO requestDAO = new BloodRequestDAO();

    public boolean createRequest(BloodRequest request) {
        return requestDAO.createRequest(request);
    }

    public BloodRequest getRequestById(int id) {
        return requestDAO.getRequestById(id);
    }

    public List<BloodRequest> getAllRequests() {
        return requestDAO.getAllRequests();
    }

    public List<BloodRequest> getRequestsByHospital(int hospitalId) {
        return requestDAO.getRequestsByHospital(hospitalId);
    }

    public boolean updateRequestStatus(int requestId, RequestStatus status) {
        return requestDAO.updateRequestStatus(requestId, status);
    }
}
