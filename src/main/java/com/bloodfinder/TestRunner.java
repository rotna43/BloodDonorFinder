package com.bloodfinder;

import com.bloodfinder.config.DBConnection;
import com.bloodfinder.dao.DonorDAO;
import com.bloodfinder.dao.HospitalDAO;
import com.bloodfinder.dao.BloodRequestDAO;
import com.bloodfinder.dao.NotificationDAO;
import com.bloodfinder.enums.BloodGroup;
import com.bloodfinder.enums.EmergencyLevel;
import com.bloodfinder.enums.RequestStatus;
import com.bloodfinder.model.BloodRequest;
import com.bloodfinder.model.Donor;
import com.bloodfinder.model.Hospital;
import com.bloodfinder.model.Notification;
import com.bloodfinder.service.MatchingService;

import java.sql.Connection;
import java.time.LocalDate;
import java.util.List;

public class TestRunner {
    public static void main(String[] args) {
        System.out.println("=========================================");
        System.out.println("  BLOOD DONOR FINDER VERIFICATION SYSTEM ");
        System.out.println("=========================================\n");

        // 1. Establish Database Connection & Initialize
        System.out.println("[Phase 1] Initializing Database...");
        Connection conn = DBConnection.getConnection();
        if (conn == null) {
            System.err.println("Database connection failed!");
            System.exit(1);
        }
        System.out.println("Active Database Type: " + DBConnection.getDbType());
        System.out.println("Database successfully initialized.\n");

        // 2. Fetch seeded data
        System.out.println("[Phase 2] Verifying Seed Data...");
        HospitalDAO hospitalDAO = new HospitalDAO();
        DonorDAO donorDAO = new DonorDAO();
        
        List<Hospital> hospitals = hospitalDAO.getAllHospitals();
        List<Donor> donors = donorDAO.getAllDonors();
        
        System.out.println("Hospitals in Database: " + hospitals.size());
        for (Hospital h : hospitals) {
            System.out.printf(" - %s at Address: '%s' (Coords: %.4f, %.4f)\n", 
                    h.getName(), h.getAddress(), h.getLatitude(), h.getLongitude());
        }
        
        System.out.println("Donors in Database: " + donors.size());
        for (Donor d : donors) {
            System.out.printf(" - %s: Blood Group: %s | Last Donation: %s (Coords: %.4f, %.4f)\n", 
                    d.getName(), d.getBloodGroup().getDisplayName(), 
                    (d.getLastDonationDate() != null ? d.getLastDonationDate() : "Never"),
                    d.getLatitude(), d.getLongitude());
        }
        System.out.println();

        // 3. Create a new Blood Request
        System.out.println("[Phase 3] Creating a Blood Request...");
        BloodRequestDAO requestDAO = new BloodRequestDAO();
        Hospital cityHospital = hospitals.stream()
                .filter(h -> "city_hospital".equals(h.getUsername()))
                .findFirst().orElse(null);

        if (cityHospital == null) {
            System.err.println("Seeded city_hospital not found!");
            System.exit(1);
        }

        BloodRequest request = new BloodRequest();
        request.setHospitalId(cityHospital.getId());
        request.setBloodGroup(BloodGroup.O_PLUS); // O+ requested
        request.setBagsRequested(3);
        request.setEmergencyLevel(EmergencyLevel.CRITICAL);
        request.setStatus(RequestStatus.PENDING);
        request.setRequestDate(LocalDate.now());

        boolean reqCreated = requestDAO.createRequest(request);
        if (reqCreated) {
            System.out.printf("Successfully posted Blood Request #%d for %s (3 bags, Urgency: %s)\n\n",
                    request.getId(), request.getBloodGroup().getDisplayName(), request.getEmergencyLevel().getDisplayName());
        } else {
            System.err.println("Failed to create blood request!");
            System.exit(1);
        }

        // 4. Run Proximity Matching Engine
        System.out.println("[Phase 4] Running Proximity Matching Engine...");
        MatchingService matchingService = new MatchingService();
        List<MatchingService.MatchResult> matches = matchingService.findMatches(request);

        System.out.println("Compatible, Eligible Donors Found: " + matches.size());
        for (MatchingService.MatchResult match : matches) {
            Donor d = match.getDonor();
            System.out.printf(" - Match: %s | Group: %s | Proximity: %s | Contact: %s\n",
                    d.getName(), d.getBloodGroup().getDisplayName(), match.getFormattedDistance(), d.getContactInfo());
        }
        System.out.println();

        // 5. Alert Matched Donors
        System.out.println("[Phase 5] Dispatching Alerts/Notifications...");
        boolean alertsSent = matchingService.notifyMatches(request, matches);
        if (alertsSent) {
            System.out.println("Alerts sent successfully to matched donors!");
            
            // Check request updated status
            BloodRequest updatedReq = requestDAO.getRequestById(request.getId());
            System.out.println("Updated Request Status: " + updatedReq.getStatus().getDisplayName());

            // Check notifications in DB
            NotificationDAO notificationDAO = new NotificationDAO();
            for (MatchingService.MatchResult match : matches) {
                List<Notification> notifs = notificationDAO.getNotificationsForDonor(match.getDonor().getId());
                if (!notifs.isEmpty()) {
                    System.out.printf(" - Notification in DB for %s: '%s'\n",
                            match.getDonor().getName(), notifs.get(0).getMessage());
                }
            }
        } else {
            System.out.println("No matching donors to alert.");
        }
        
        System.out.println("\n=========================================");
        System.out.println("  VERIFICATION COMPLETED SUCCESSFULLY    ");
        System.out.println("=========================================");
    }
}
