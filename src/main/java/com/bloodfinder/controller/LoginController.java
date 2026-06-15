package com.bloodfinder.controller;

import com.bloodfinder.Main;
import com.bloodfinder.dao.DonorDAO;
import com.bloodfinder.dao.HospitalDAO;
import com.bloodfinder.enums.BloodGroup;
import com.bloodfinder.model.Donor;
import com.bloodfinder.model.Hospital;
import com.bloodfinder.util.ValidationUtil;

import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

import java.io.IOException;
import java.time.LocalDate;

public class LoginController {

    @FXML private Label lblStatus;
    @FXML private VBox vboxLogin;
    @FXML private VBox vboxRegister;

    // Login Fields
    @FXML private TextField txtLoginUsername;
    @FXML private PasswordField txtLoginPassword;

    // Registration Fields
    @FXML private ComboBox<String> cmbRole;
    @FXML private TextField txtRegName;
    @FXML private TextField txtRegUsername;
    @FXML private PasswordField txtRegPassword;
    @FXML private TextField txtRegContact;
    @FXML private TextField txtRegLat;
    @FXML private TextField txtRegLng;

    // Donor Registration Specific Fields
    @FXML private HBox hboxDonorFields;
    @FXML private ComboBox<String> cmbBloodGroup;
    @FXML private DatePicker dpLastDonation;

    // Hospital Registration Specific Fields
    @FXML private VBox vboxHospitalFields;
    @FXML private TextField txtRegAddress;

    private final HospitalDAO hospitalDAO = new HospitalDAO();
    private final DonorDAO donorDAO = new DonorDAO();

    @FXML
    public void initialize() {
        // Initialize roles combo
        cmbRole.setItems(FXCollections.observableArrayList("Donor", "Hospital"));
        cmbRole.setValue("Donor");

        // Initialize blood groups combo
        for (BloodGroup bg : BloodGroup.values()) {
            cmbBloodGroup.getItems().add(bg.getDisplayName());
        }
        if (!cmbBloodGroup.getItems().isEmpty()) {
            cmbBloodGroup.setValue(cmbBloodGroup.getItems().get(0));
        }

        // Setup managed property links so layout updates when visible status toggles
        vboxLogin.managedProperty().bind(vboxLogin.visibleProperty());
        vboxRegister.managedProperty().bind(vboxRegister.visibleProperty());
        hboxDonorFields.managedProperty().bind(hboxDonorFields.visibleProperty());
        vboxHospitalFields.managedProperty().bind(vboxHospitalFields.visibleProperty());
    }

    @FXML
    private void toggleForm() {
        lblStatus.setVisible(false);
        if (vboxLogin.isVisible()) {
            vboxLogin.setVisible(false);
            vboxRegister.setVisible(true);
        } else {
            vboxRegister.setVisible(false);
            vboxLogin.setVisible(true);
        }
    }

    @FXML
    private void handleRoleChange() {
        String role = cmbRole.getValue();
        if ("Donor".equalsIgnoreCase(role)) {
            hboxDonorFields.setVisible(true);
            vboxHospitalFields.setVisible(false);
        } else {
            hboxDonorFields.setVisible(false);
            vboxHospitalFields.setVisible(true);
        }
    }

    @FXML
    private void handleLogin() {
        lblStatus.setVisible(false);
        String username = txtLoginUsername.getText();
        String password = txtLoginPassword.getText();

        if (ValidationUtil.isEmpty(username) || ValidationUtil.isEmpty(password)) {
            showError("Please fill in all fields.");
            return;
        }

        String role = hospitalDAO.authenticate(username.trim(), password);
        if (role == null) {
            showError("Invalid username or password.");
            return;
        }

        try {
            if ("HOSPITAL".equalsIgnoreCase(role)) {
                Hospital hospital = hospitalDAO.getHospitalByUsername(username.trim());
                Main.showDashboardView(hospital, "HOSPITAL");
            } else {
                Donor donor = donorDAO.getDonorByUsername(username.trim());
                Main.showDashboardView(donor, "DONOR");
            }
        } catch (IOException e) {
            e.printStackTrace();
            showError("Navigation error: Unable to load dashboard.");
        }
    }

    @FXML
    private void handleRegister() {
        lblStatus.setVisible(false);

        String role = cmbRole.getValue();
        String name = txtRegName.getText();
        String username = txtRegUsername.getText();
        String password = txtRegPassword.getText();
        String contact = txtRegContact.getText();
        String latStr = txtRegLat.getText();
        String lngStr = txtRegLng.getText();

        // Validate Common Fields
        if (ValidationUtil.isEmpty(name) || ValidationUtil.isEmpty(username) || 
            ValidationUtil.isEmpty(password) || ValidationUtil.isEmpty(contact) || 
            ValidationUtil.isEmpty(latStr) || ValidationUtil.isEmpty(lngStr)) {
            showError("Please fill in all general fields.");
            return;
        }

        if (password.length() < 6) {
            showError("Password must be at least 6 characters.");
            return;
        }

        if (!ValidationUtil.isValidPhone(contact)) {
            showError("Please enter a valid contact number.");
            return;
        }

        if (!ValidationUtil.isValidCoordinates(latStr, lngStr)) {
            showError("Please enter valid decimal coordinates (Lat: -90 to 90, Lng: -180 to 180).");
            return;
        }

        double latitude = Double.parseDouble(latStr);
        double longitude = Double.parseDouble(lngStr);

        // Check if username is taken
        if (hospitalDAO.getHospitalByUsername(username.trim()) != null || 
            donorDAO.getDonorByUsername(username.trim()) != null) {
            showError("Username is already taken.");
            return;
        }

        if ("Donor".equalsIgnoreCase(role)) {
            // Register Donor
            String bgName = cmbBloodGroup.getValue();
            BloodGroup bloodGroup = BloodGroup.fromDisplayName(bgName);
            LocalDate lastDonation = dpLastDonation.getValue();

            Donor donor = new Donor(0, username.trim(), name.trim(), bloodGroup, lastDonation, latitude, longitude, contact.trim());
            boolean success = donorDAO.registerDonor(donor, password);
            if (success) {
                showSuccess("Donor registered successfully! Please log in.");
                clearRegFields();
                toggleForm();
                txtLoginUsername.setText(username);
            } else {
                showError("Registration failed. Try a different username.");
            }
        } else {
            // Register Hospital
            String address = txtRegAddress.getText();
            if (ValidationUtil.isEmpty(address)) {
                showError("Please enter physical address.");
                return;
            }

            Hospital hospital = new Hospital(0, username.trim(), name.trim(), address.trim(), latitude, longitude, contact.trim());
            boolean success = hospitalDAO.registerHospital(hospital, password);
            if (success) {
                showSuccess("Hospital registered successfully! Please log in.");
                clearRegFields();
                toggleForm();
                txtLoginUsername.setText(username);
            } else {
                showError("Registration failed. Try a different username.");
            }
        }
    }

    private void clearRegFields() {
        txtRegName.clear();
        txtRegUsername.clear();
        txtRegPassword.clear();
        txtRegContact.clear();
        txtRegLat.clear();
        txtRegLng.clear();
        txtRegAddress.clear();
        dpLastDonation.setValue(null);
    }

    private void showError(String msg) {
        lblStatus.setStyle("-fx-text-fill: #ff4d6d; -fx-font-weight: bold; -fx-alignment: center;");
        lblStatus.setText(msg);
        lblStatus.setVisible(true);
    }

    private void showSuccess(String msg) {
        lblStatus.setStyle("-fx-text-fill: #4cc9f0; -fx-font-weight: bold; -fx-alignment: center;");
        lblStatus.setText(msg);
        lblStatus.setVisible(true);
    }
}
