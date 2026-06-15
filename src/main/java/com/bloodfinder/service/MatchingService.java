package com.bloodfinder.service;

import com.bloodfinder.dao.DonorDAO;
import com.bloodfinder.dao.HospitalDAO;
import com.bloodfinder.enums.RequestStatus;
import com.bloodfinder.model.BloodRequest;
import com.bloodfinder.model.Donor;
import com.bloodfinder.model.Hospital;
import com.bloodfinder.model.Notification;
import com.bloodfinder.util.DistanceCalculator;
import com.bloodfinder.util.EligibilityChecker;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

public class MatchingService {
    private final DonorDAO donorDAO = new DonorDAO();
    private final HospitalDAO hospitalDAO = new HospitalDAO();
    private final NotificationService notificationService = new NotificationService();
    private final RequestService requestService = new RequestService();

    public static class MatchResult {
        private final Donor donor;
        private final double distanceKm;

        public MatchResult(Donor donor, double distanceKm) {
            this.donor = donor;
            this.distanceKm = distanceKm;
        }

        public Donor getDonor() {
            return donor;
        }

        public double getDistanceKm() {
            return distanceKm;
        }

        public String getFormattedDistance() {
            return String.format("%.2f km", distanceKm);
        }
    }

    /**
     * Finds compatible and eligible donors for a given BloodRequest, sorted by distance from requesting hospital.
     */
    public List<MatchResult> findMatches(BloodRequest request) {
        Hospital hospital = hospitalDAO.getHospitalById(request.getHospitalId());
        if (hospital == null) {
            System.err.println("Matching error: Hospital not found for request " + request.getId());
            return new ArrayList<>();
        }

        List<Donor> allDonors = donorDAO.getAllDonors();
        LocalDate now = LocalDate.now();

        return allDonors.stream()
                // 1. Check blood group compatibility
                .filter(donor -> request.getBloodGroup().isCompatibleRecipientOf(donor.getBloodGroup()))
                // 2. Check eligibility (56-day cooldown)
                .filter(donor -> EligibilityChecker.isEligible(donor.getLastDonationDate(), now))
                // 3. Compute distance and wrap in MatchResult
                .map(donor -> {
                    double dist = DistanceCalculator.calculateDistance(
                            hospital.getLatitude(), hospital.getLongitude(),
                            donor.getLatitude(), donor.getLongitude()
                    );
                    return new MatchResult(donor, dist);
                })
                // 4. Sort by distance (closest first)
                .sorted(Comparator.comparingDouble(MatchResult::getDistanceKm))
                .collect(Collectors.toList());
    }

    /**
     * Dispatches notifications to matched donors and updates request status to MATCHED.
     */
    public boolean notifyMatches(BloodRequest request, List<MatchResult> matches) {
        if (matches.isEmpty()) {
            return false;
        }

        Hospital hospital = hospitalDAO.getHospitalById(request.getHospitalId());
        String hospitalName = (hospital != null) ? hospital.getName() : "A local hospital";

        for (MatchResult match : matches) {
            Notification notif = new Notification();
            notif.setDonorId(match.getDonor().getId());
            notif.setRequestId(request.getId());
            
            String msg = String.format("URGENT: %s needs %d bag(s) of %s blood. You are %.1f km away. Please contact them!",
                    hospitalName, request.getBagsRequested(), request.getBloodGroup().getDisplayName(), match.getDistanceKm());
            
            notif.setMessage(msg);
            notif.setRead(false);
            notif.setTimestamp(LocalDateTime.now());
            
            notificationService.createNotification(notif);
        }

        // Update request status to MATCHED
        requestService.updateRequestStatus(request.getId(), RequestStatus.MATCHED);
        return true;
    }
}
