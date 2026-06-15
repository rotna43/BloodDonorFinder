package com.bloodfinder.service;

import com.bloodfinder.dao.DonorDAO;
import com.bloodfinder.model.Donor;
import com.bloodfinder.util.EligibilityChecker;

import java.time.LocalDate;
import java.util.List;

public class DonorService {
    private final DonorDAO donorDAO = new DonorDAO();

    public boolean registerDonor(Donor donor, String password) {
        return donorDAO.registerDonor(donor, password);
    }

    public Donor getDonorByUsername(String username) {
        return donorDAO.getDonorByUsername(username);
    }

    public Donor getDonorById(int id) {
        return donorDAO.getDonorById(id);
    }

    public List<Donor> getAllDonors() {
        return donorDAO.getAllDonors();
    }

    public boolean updateDonor(Donor donor) {
        return donorDAO.updateDonor(donor);
    }

    public boolean isDonorEligible(Donor donor) {
        return EligibilityChecker.isEligible(donor.getLastDonationDate(), LocalDate.now());
    }

    public long getDaysUntilEligible(Donor donor) {
        return EligibilityChecker.getDaysRemaining(donor.getLastDonationDate(), LocalDate.now());
    }

    public boolean updateLastDonationDate(int donorId, LocalDate date) {
        return donorDAO.updateLastDonationDate(donorId, date);
    }
}
