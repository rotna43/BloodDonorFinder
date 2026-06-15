package com.bloodfinder.controller;

import com.bloodfinder.dao.DonorDAO;
import com.bloodfinder.enums.BloodGroup;
import com.bloodfinder.model.Donor;
import com.bloodfinder.model.Hospital;
import com.bloodfinder.util.DistanceCalculator;
import com.bloodfinder.util.EligibilityChecker;
import com.bloodfinder.util.ValidationUtil;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.VBox;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

public class DonorController {

    @FXML private ComboBox<String> cmbFilterBloodGroup;
    @FXML private Button btnClearFilter;
    @FXML private Label lblFilterStatus;

    @FXML private TableView<Donor> tblDonors;
    @FXML private TableColumn<Donor, Integer> colId;
    @FXML private TableColumn<Donor, String> colName;
    @FXML private TableColumn<Donor, String> colBloodGroup;
    @FXML private TableColumn<Donor, String> colLastDonation;
    @FXML private TableColumn<Donor, String> colEligibility;
    @FXML private TableColumn<Donor, String> colContact;
    @FXML private TableColumn<Donor, String> colDistance;

    // Quick Register Panel
    @FXML private VBox vboxAddDonor;
    @FXML private TextField txtAddName;
    @FXML private TextField txtAddUsername;
    @FXML private PasswordField txtAddPassword;
    @FXML private TextField txtAddContact;
    @FXML private ComboBox<String> cmbAddBloodGroup;
    @FXML private DatePicker dpAddLastDonation;
    @FXML private TextField txtAddLat;
    @FXML private TextField txtAddLng;
    @FXML private Button btnAddDonor;
    @FXML private Label lblAddStatus;

    private final DonorDAO donorDAO = new DonorDAO();
    private Hospital currentHospital = null;
    private String userRole = "";
    private DashboardController dashboardController;

    @FXML
    public void initialize() {
        // Initialize columns
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colName.setCellValueFactory(new PropertyValueFactory<>("name"));
        
        colBloodGroup.setCellValueFactory(cellData -> 
            new SimpleStringProperty(cellData.getValue().getBloodGroup().getDisplayName()));
        
        colLastDonation.setCellValueFactory(cellData -> {
            LocalDate date = cellData.getValue().getLastDonationDate();
            return new SimpleStringProperty(date == null ? "Never" : date.toString());
        });

        colEligibility.setCellValueFactory(cellData -> {
            Donor donor = cellData.getValue();
            boolean eligible = EligibilityChecker.isEligible(donor.getLastDonationDate(), LocalDate.now());
            if (eligible) {
                return new SimpleStringProperty("Eligible");
            } else {
                long remaining = EligibilityChecker.getDaysRemaining(donor.getLastDonationDate(), LocalDate.now());
                return new SimpleStringProperty("Cooldown (" + remaining + " d)");
            }
        });

        colContact.setCellValueFactory(cellData -> {
            // For privacy, mask contact if a Donor is viewing, show fully to Hospital
            if ("DONOR".equalsIgnoreCase(userRole)) {
                String raw = cellData.getValue().getContactInfo();
                if (raw != null && raw.length() > 4) {
                    return new SimpleStringProperty(raw.substring(0, 3) + "-****");
                }
                return new SimpleStringProperty("***-***");
            }
            return new SimpleStringProperty(cellData.getValue().getContactInfo());
        });

        colDistance.setCellValueFactory(cellData -> {
            if (currentHospital != null) {
                Donor d = cellData.getValue();
                double dist = DistanceCalculator.calculateDistance(
                        currentHospital.getLatitude(), currentHospital.getLongitude(),
                        d.getLatitude(), d.getLongitude()
                );
                return new SimpleStringProperty(String.format("%.2f km", dist));
            }
            return new SimpleStringProperty("N/A");
        });

        // Initialize blood group filters
        cmbFilterBloodGroup.getItems().add("All");
        for (BloodGroup bg : BloodGroup.values()) {
            cmbFilterBloodGroup.getItems().add(bg.getDisplayName());
            cmbAddBloodGroup.getItems().add(bg.getDisplayName());
        }
        cmbFilterBloodGroup.setValue("All");
        if (!cmbAddBloodGroup.getItems().isEmpty()) {
            cmbAddBloodGroup.setValue(cmbAddBloodGroup.getItems().get(0));
        }

        vboxAddDonor.managedProperty().bind(vboxAddDonor.visibleProperty());
    }

    public void setSessionContext(Object user, String role, DashboardController parent) {
        this.userRole = role;
        this.dashboardController = parent;

        if ("HOSPITAL".equalsIgnoreCase(role)) {
            this.currentHospital = (Hospital) user;
            vboxAddDonor.setVisible(true);
        } else {
            this.currentHospital = null;
            vboxAddDonor.setVisible(false);
        }

        loadDonorsData();
    }

    public void loadDonorsData() {
        List<Donor> allDonors = donorDAO.getAllDonors();
        String filterVal = cmbFilterBloodGroup.getValue();

        if (filterVal != null && !"All".equalsIgnoreCase(filterVal)) {
            BloodGroup targetGroup = BloodGroup.fromDisplayName(filterVal);
            allDonors = allDonors.stream()
                    .filter(d -> d.getBloodGroup() == targetGroup)
                    .collect(Collectors.toList());
            lblFilterStatus.setText("Filtered Group: " + filterVal);
        } else {
            lblFilterStatus.setText("Showing all registered donors");
        }

        ObservableList<Donor> list = FXCollections.observableArrayList(allDonors);
        tblDonors.setItems(list);
    }

    @FXML
    private void handleFilterChange() {
        loadDonorsData();
    }

    @FXML
    private void handleClearFilter() {
        cmbFilterBloodGroup.setValue("All");
        loadDonorsData();
    }

    @FXML
    private void handleAddDonor() {
        lblAddStatus.setVisible(false);

        String name = txtAddName.getText();
        String username = txtAddUsername.getText();
        String password = txtAddPassword.getText();
        String contact = txtAddContact.getText();
        String latStr = txtAddLat.getText();
        String lngStr = txtAddLng.getText();
        String bgName = cmbAddBloodGroup.getValue();
        LocalDate lastDonation = dpAddLastDonation.getValue();

        // Validations
        if (ValidationUtil.isEmpty(name) || ValidationUtil.isEmpty(username) || 
            ValidationUtil.isEmpty(password) || ValidationUtil.isEmpty(contact) || 
            ValidationUtil.isEmpty(latStr) || ValidationUtil.isEmpty(lngStr)) {
            showError("Fill in all registration fields.");
            return;
        }

        if (password.length() < 6) {
            showError("Password must be >= 6 chars.");
            return;
        }

        if (!ValidationUtil.isValidPhone(contact)) {
            showError("Enter a valid phone number.");
            return;
        }

        if (!ValidationUtil.isValidCoordinates(latStr, lngStr)) {
            showError("Enter valid coords.");
            return;
        }

        double latitude = Double.parseDouble(latStr);
        double longitude = Double.parseDouble(lngStr);
        BloodGroup bloodGroup = BloodGroup.fromDisplayName(bgName);

        // Check unique username
        if (donorDAO.getDonorByUsername(username.trim()) != null) {
            showError("Username is already taken.");
            return;
        }

        Donor newDonor = new Donor(0, username.trim(), name.trim(), bloodGroup, lastDonation, latitude, longitude, contact.trim());
        boolean success = donorDAO.registerDonor(newDonor, password);

        if (success) {
            showSuccess("Donor registered!");
            clearAddFields();
            loadDonorsData();
            
            // Notify Dashboard controller to refresh global stats
            if (dashboardController != null) {
                dashboardController.updateGeneralStats();
            }
        } else {
            showError("Registration failed.");
        }
    }

    private void clearAddFields() {
        txtAddName.clear();
        txtAddUsername.clear();
        txtAddPassword.clear();
        txtAddContact.clear();
        txtAddLat.clear();
        txtAddLng.clear();
        dpAddLastDonation.setValue(null);
    }

    private void showError(String msg) {
        lblAddStatus.setStyle("-fx-text-fill: #ff4d6d; -fx-font-weight: bold;");
        lblAddStatus.setText(msg);
        lblAddStatus.setVisible(true);
    }

    private void showSuccess(String msg) {
        lblAddStatus.setStyle("-fx-text-fill: #4cc9f0; -fx-font-weight: bold;");
        lblAddStatus.setText(msg);
        lblAddStatus.setVisible(true);
    }
}
