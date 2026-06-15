package com.bloodfinder.controller;

import com.bloodfinder.Main;
import com.bloodfinder.dao.DonorDAO;
import com.bloodfinder.dao.HospitalDAO;
import com.bloodfinder.dao.BloodRequestDAO;
import com.bloodfinder.dao.NotificationDAO;
import com.bloodfinder.enums.RequestStatus;
import com.bloodfinder.model.Donor;
import com.bloodfinder.model.Hospital;
import com.bloodfinder.model.Notification;
import com.bloodfinder.model.BloodRequest;
import com.bloodfinder.service.DonorService;
import com.bloodfinder.service.NotificationService;
import com.bloodfinder.util.EligibilityChecker;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

import java.io.IOException;
import java.time.LocalDate;
import java.util.List;

public class DashboardController {

    @FXML private Button btnNavSummary;
    @FXML private Button btnNavDonors;
    @FXML private Button btnNavHospitals;
    @FXML private Button btnNavRequests;
    @FXML private Button btnLogout;

    @FXML private Label lblSessionName;
    @FXML private Label lblSessionRole;

    @FXML private StackPane contentArea;
    @FXML private VBox vboxSummary;

    // Stats Labels
    @FXML private Label lblStatDonors;
    @FXML private Label lblStatRequests;
    @FXML private Label lblStatLabel3;
    @FXML private Label lblStatValue3;

    // Dynamic Summary Views
    @FXML private Label lblRoleSectionTitle;
    @FXML private VBox vboxRoleContent;

    private Object sessionUser;
    private String userRole;

    private Parent donorView;
    private Parent hospitalView;
    private Parent requestView;

    private DonorController donorController;
    private HospitalController hospitalController;
    private RequestController requestController;

    private final DonorDAO donorDAO = new DonorDAO();
    private final HospitalDAO hospitalDAO = new HospitalDAO();
    private final BloodRequestDAO requestDAO = new BloodRequestDAO();
    private final NotificationDAO notificationDAO = new NotificationDAO();
    private final DonorService donorService = new DonorService();
    private final NotificationService notificationService = new NotificationService();

    @FXML
    public void initialize() {
        setActiveTabStyle(btnNavSummary);
    }

    public void initializeSession(Object user, String role) {
        this.sessionUser = user;
        this.userRole = role;

        // Load sub-views first
        loadSubViews();

        if ("HOSPITAL".equalsIgnoreCase(role)) {
            Hospital hospital = (Hospital) user;
            lblSessionName.setText(hospital.getName());
            lblSessionRole.setText("Hospital User");
            
            // Set up Hospital views
            btnNavRequests.setVisible(true);
            btnNavRequests.setManaged(true);
            
            loadHospitalSummary(hospital);
        } else {
            Donor donor = (Donor) user;
            lblSessionName.setText(donor.getName());
            lblSessionRole.setText("Donor User");
            
            // Donors don't create requests, hide tab
            btnNavRequests.setVisible(false);
            btnNavRequests.setManaged(false);
            
            loadDonorSummary(donor);
        }

        updateGeneralStats();
    }

    private void loadSubViews() {
        try {
            // Load Donors Registry
            FXMLLoader donorLoader = new FXMLLoader(getClass().getResource("/fxml/donor.fxml"));
            donorView = donorLoader.load();
            donorController = donorLoader.getController();
            donorController.setSessionContext(sessionUser, userRole, this);
            contentArea.getChildren().add(donorView);
            donorView.setVisible(false);

            // Load Partner Hospitals
            FXMLLoader hospitalLoader = new FXMLLoader(getClass().getResource("/fxml/hospital.fxml"));
            hospitalView = hospitalLoader.load();
            hospitalController = hospitalLoader.getController();
            contentArea.getChildren().add(hospitalView);
            hospitalView.setVisible(false);

            // Load Blood Requests (only relevant/functional for Hospitals)
            if ("HOSPITAL".equalsIgnoreCase(userRole)) {
                FXMLLoader reqLoader = new FXMLLoader(getClass().getResource("/fxml/request.fxml"));
                requestView = reqLoader.load();
                requestController = reqLoader.getController();
                requestController.setSessionContext((Hospital) sessionUser);
                contentArea.getChildren().add(requestView);
                requestView.setVisible(false);
            }
        } catch (IOException e) {
            System.err.println("Error loading sub views: " + e.getMessage());
            e.printStackTrace();
        }
    }

    public void updateGeneralStats() {
        // Compute statistics for dashboards
        int totalDonors = donorDAO.getAllDonors().size();
        List<BloodRequest> allReqs = requestDAO.getAllRequests();
        
        long activeRequests = allReqs.stream()
                .filter(r -> r.getStatus() == RequestStatus.PENDING || r.getStatus() == RequestStatus.MATCHED)
                .count();

        long fulfilledRequests = allReqs.stream()
                .filter(r -> r.getStatus() == RequestStatus.FULFILLED)
                .count();

        lblStatDonors.setText(String.valueOf(totalDonors));
        lblStatRequests.setText(String.valueOf(activeRequests));

        if ("HOSPITAL".equalsIgnoreCase(userRole)) {
            lblStatLabel3.setText("FULFILLED REQUESTS");
            lblStatValue3.setText(String.valueOf(fulfilledRequests));
            lblStatValue3.setStyle("-fx-font-size: 32px; -fx-font-weight: bold; -fx-text-fill: #4cc9f0;");
        } else {
            // For Donor, show their personal unread notifications count in third stat card
            Donor donor = (Donor) sessionUser;
            int unread = notificationDAO.getUnreadCountForDonor(donor.getId());
            lblStatLabel3.setText("UNREAD ALERTS");
            lblStatValue3.setText(String.valueOf(unread));
            if (unread > 0) {
                lblStatValue3.setStyle("-fx-font-size: 32px; -fx-font-weight: bold; -fx-text-fill: #ff4d6d;");
            } else {
                lblStatValue3.setStyle("-fx-font-size: 32px; -fx-font-weight: bold; -fx-text-fill: #8a8a93;");
            }
        }
    }

    private void loadHospitalSummary(Hospital hospital) {
        lblRoleSectionTitle.setText("Hospital Action Portal");
        vboxRoleContent.getChildren().clear();
        vboxRoleContent.setSpacing(15.0);

        Label lblWelcome = new Label("Welcome to the Blood Donor Finder matching system. Use the navigation panel on the left to:");
        lblWelcome.setStyle("-fx-font-size: 14px; -fx-text-fill: #e0e0e6;");
        
        Label lblStep1 = new Label("• View and search eligible donors in the Donors Directory.");
        lblStep1.setStyle("-fx-text-fill: #b0b0b8; -fx-padding: 0 0 0 10;");
        Label lblStep2 = new Label("• Post new blood requirements and run proximity matching in Blood Requests.");
        lblStep2.setStyle("-fx-text-fill: #b0b0b8; -fx-padding: 0 0 0 10;");

        VBox bulletBox = new VBox(5, lblStep1, lblStep2);

        // Recent Requests Sub-section
        Label lblRecentReqs = new Label("Your Recent Blood Requests:");
        lblRecentReqs.setStyle("-fx-font-weight: bold; -fx-font-size: 15px; -fx-text-fill: #ff4d6d; -fx-padding: 10 0 0 0;");

        VBox reqList = new VBox(8);
        List<BloodRequest> myRequests = requestDAO.getRequestsByHospital(hospital.getId());
        if (myRequests.isEmpty()) {
            Label lblEmpty = new Label("No recent blood requests found. Head to 'Blood Requests' to create one.");
            lblEmpty.setStyle("-fx-text-fill: #8a8a93; -fx-font-style: italic;");
            reqList.getChildren().add(lblEmpty);
        } else {
            // Limit to 3 recent
            int count = 0;
            for (BloodRequest req : myRequests) {
                if (count++ >= 3) break;
                HBox row = new HBox(15);
                row.setStyle("-fx-background-color: #1e1e24; -fx-padding: 10px; -fx-background-radius: 6px; -fx-alignment: center-left;");
                
                Label lblReqInfo = new Label(String.format("Req #%d: %s (%d bags) - Urgency: %s", 
                        req.getId(), req.getBloodGroup().getDisplayName(), req.getBagsRequested(), req.getEmergencyLevel().getDisplayName()));
                lblReqInfo.setStyle("-fx-text-fill: white; -fx-font-weight: bold;");
                
                Label lblStatus = new Label(req.getStatus().getDisplayName());
                if (req.getStatus() == RequestStatus.PENDING) {
                    lblStatus.setStyle("-fx-text-fill: #ffb703; -fx-font-weight: bold;");
                } else if (req.getStatus() == RequestStatus.MATCHED) {
                    lblStatus.setStyle("-fx-text-fill: #4cc9f0; -fx-font-weight: bold;");
                } else {
                    lblStatus.setStyle("-fx-text-fill: #52b788; -fx-font-weight: bold;");
                }
                
                row.getChildren().addAll(lblReqInfo, lblStatus);
                reqList.getChildren().add(row);
            }
        }

        vboxRoleContent.getChildren().addAll(lblWelcome, bulletBox, lblRecentReqs, reqList);
    }

    private void loadDonorSummary(Donor donor) {
        lblRoleSectionTitle.setText("Donor Information & Alerts");
        vboxRoleContent.getChildren().clear();
        vboxRoleContent.setSpacing(15.0);

        // Info HBox
        HBox profileInfo = new HBox(30);
        profileInfo.setStyle("-fx-background-color: #1a1a24; -fx-padding: 15px; -fx-background-radius: 8px;");
        
        VBox col1 = new VBox(5);
        Label lblName = new Label("Donor: " + donor.getName());
        lblName.setStyle("-fx-font-weight: bold; -fx-font-size: 15px;");
        Label lblGroup = new Label("Blood Group: " + donor.getBloodGroup().getDisplayName());
        lblGroup.setStyle("-fx-text-fill: #ff4d6d; -fx-font-weight: bold;");
        col1.getChildren().addAll(lblName, lblGroup);

        VBox col2 = new VBox(5);
        LocalDate lastDate = donor.getLastDonationDate();
        Label lblLastDon = new Label("Last Donated: " + (lastDate == null ? "Never" : lastDate.toString()));
        lblLastDon.setStyle("-fx-text-fill: #b0b0b8;");
        
        boolean eligible = donorService.isDonorEligible(donor);
        Label lblElig = new Label(eligible ? "Status: Eligible to Donate" : "Status: Cooldown Interval");
        lblElig.setStyle(eligible ? "-fx-text-fill: #52b788; -fx-font-weight: bold;" : "-fx-text-fill: #ff4d6d; -fx-font-weight: bold;");
        
        if (!eligible) {
            long remaining = donorService.getDaysUntilEligible(donor);
            lblElig.setText(String.format("Status: Cooldown (%d days remaining)", remaining));
        }
        col2.getChildren().addAll(lblLastDon, lblElig);

        Button btnDonatedToday = new Button("I Donated Today");
        btnDonatedToday.setOnAction(e -> {
            LocalDate today = LocalDate.now();
            boolean ok = donorDAO.updateLastDonationDate(donor.getId(), today);
            if (ok) {
                donor.setLastDonationDate(today);
                // Reload summary & stats
                loadDonorSummary(donor);
                updateGeneralStats();
                // If donor registry view is loaded, tell it to update list
                if (donorController != null) {
                    donorController.loadDonorsData();
                }
            }
        });
        btnDonatedToday.getStyleClass().add("button");

        profileInfo.getChildren().addAll(col1, col2, btnDonatedToday);

        // Notifications List
        Label lblAlertTitle = new Label("Urgent Donation Alerts for You:");
        lblAlertTitle.setStyle("-fx-font-weight: bold; -fx-font-size: 15px; -fx-text-fill: #ff4d6d;");

        VBox alertList = new VBox(8);
        List<Notification> alerts = notificationDAO.getNotificationsForDonor(donor.getId());
        if (alerts.isEmpty()) {
            Label lblEmpty = new Label("No alerts or matching requests found yet.");
            lblEmpty.setStyle("-fx-text-fill: #8a8a93; -fx-font-style: italic;");
            alertList.getChildren().add(lblEmpty);
        } else {
            Button btnMarkAll = new Button("Mark All as Read");
            btnMarkAll.getStyleClass().add("button-secondary");
            btnMarkAll.setOnAction(e -> {
                for (Notification n : alerts) {
                    notificationDAO.markAsRead(n.getId());
                }
                loadDonorSummary(donor);
                updateGeneralStats();
            });
            alertList.getChildren().add(btnMarkAll);

            for (Notification n : alerts) {
                VBox box = new VBox(5);
                box.setStyle(n.isRead() ? 
                        "-fx-background-color: #1a1a20; -fx-padding: 10px; -fx-background-radius: 6px; -fx-opacity: 0.6;" : 
                        "-fx-background-color: #241c20; -fx-padding: 10px; -fx-background-radius: 6px; -fx-border-color: #ff4d6d; -fx-border-width: 0 0 0 3;");
                
                Label lblMsg = new Label(n.getMessage());
                lblMsg.setStyle("-fx-text-fill: white; -fx-font-size: 13px;");
                lblMsg.setWrapText(true);

                HBox foot = new HBox(20);
                Label lblTime = new Label(n.getTimestamp().toLocalDate().toString() + " " + n.getTimestamp().toLocalTime().toString().substring(0, 5));
                lblTime.getStyleClass().add("label-sub");
                foot.getChildren().add(lblTime);

                if (!n.isRead()) {
                    Hyperlink lnkRead = new Hyperlink("Mark as Read");
                    lnkRead.setOnAction(e -> {
                        boolean ok = notificationDAO.markAsRead(n.getId());
                        if (ok) {
                            loadDonorSummary(donor);
                            updateGeneralStats();
                        }
                    });
                    foot.getChildren().add(lnkRead);
                }
                box.getChildren().addAll(lblMsg, foot);
                alertList.getChildren().add(box);
            }
        }

        vboxRoleContent.getChildren().addAll(profileInfo, lblAlertTitle, alertList);
    }

    @FXML
    private void handleNavSummary() {
        setActiveTabStyle(btnNavSummary);
        vboxSummary.setVisible(true);
        if (donorView != null) donorView.setVisible(false);
        if (hospitalView != null) hospitalView.setVisible(false);
        if (requestView != null) requestView.setVisible(false);

        // Update stats and role view
        if ("HOSPITAL".equalsIgnoreCase(userRole)) {
            loadHospitalSummary((Hospital) sessionUser);
        } else {
            // Re-fetch donor details to ensure updated date/status
            Donor freshDonor = donorDAO.getDonorById(((Donor) sessionUser).getId());
            if (freshDonor != null) {
                sessionUser = freshDonor;
            }
            loadDonorSummary((Donor) sessionUser);
        }
        updateGeneralStats();
    }

    @FXML
    private void handleNavDonors() {
        setActiveTabStyle(btnNavDonors);
        vboxSummary.setVisible(false);
        if (donorView != null) donorView.setVisible(true);
        if (hospitalView != null) hospitalView.setVisible(false);
        if (requestView != null) requestView.setVisible(false);

        // Tell donor controller to reload data in case anything changed
        if (donorController != null) {
            donorController.loadDonorsData();
        }
    }

    @FXML
    private void handleNavHospitals() {
        setActiveTabStyle(btnNavHospitals);
        vboxSummary.setVisible(false);
        if (donorView != null) donorView.setVisible(false);
        if (hospitalView != null) hospitalView.setVisible(true);
        if (requestView != null) requestView.setVisible(false);

        if (hospitalController != null) {
            hospitalController.loadHospitalsData();
        }
    }

    @FXML
    private void handleNavRequests() {
        if (!"HOSPITAL".equalsIgnoreCase(userRole)) return;
        
        setActiveTabStyle(btnNavRequests);
        vboxSummary.setVisible(false);
        if (donorView != null) donorView.setVisible(false);
        if (hospitalView != null) hospitalView.setVisible(false);
        if (requestView != null) requestView.setVisible(true);

        // Tell request controller to refresh requests
        if (requestController != null) {
            requestController.loadRequests();
        }
    }

    @FXML
    private void handleLogout() {
        try {
            sessionUser = null;
            userRole = null;
            Main.showLoginView();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void setActiveTabStyle(Button activeBtn) {
        btnNavSummary.getStyleClass().remove("sidebar-btn-active");
        btnNavDonors.getStyleClass().remove("sidebar-btn-active");
        btnNavHospitals.getStyleClass().remove("sidebar-btn-active");
        btnNavRequests.getStyleClass().remove("sidebar-btn-active");

        btnNavSummary.getStyleClass().add("sidebar-btn");
        btnNavDonors.getStyleClass().add("sidebar-btn");
        btnNavHospitals.getStyleClass().add("sidebar-btn");
        btnNavRequests.getStyleClass().add("sidebar-btn");

        activeBtn.getStyleClass().remove("sidebar-btn");
        activeBtn.getStyleClass().add("sidebar-btn-active");
    }
}
