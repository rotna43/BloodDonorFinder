package com.bloodfinder.controller;

import com.bloodfinder.dao.BloodRequestDAO;
import com.bloodfinder.enums.BloodGroup;
import com.bloodfinder.enums.EmergencyLevel;
import com.bloodfinder.enums.RequestStatus;
import com.bloodfinder.model.BloodRequest;
import com.bloodfinder.model.Hospital;
import com.bloodfinder.service.MatchingService;
import com.bloodfinder.util.ValidationUtil;

import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.VBox;

import java.time.LocalDate;
import java.util.List;

public class RequestController {

    // Post Request Fields
    @FXML private ComboBox<String> cmbReqBloodGroup;
    @FXML private TextField txtReqBags;
    @FXML private ComboBox<String> cmbReqUrgency;
    @FXML private Button btnCreateRequest;
    @FXML private Label lblCreateStatus;

    // Requests Table
    @FXML private TableView<BloodRequest> tblRequests;
    @FXML private TableColumn<BloodRequest, Integer> colReqId;
    @FXML private TableColumn<BloodRequest, String> colReqBlood;
    @FXML private TableColumn<BloodRequest, Integer> colReqBags;
    @FXML private TableColumn<BloodRequest, String> colReqUrgency;
    @FXML private TableColumn<BloodRequest, String> colReqStatus;
    @FXML private TableColumn<BloodRequest, String> colReqDate;

    // Matching Panel
    @FXML private VBox vboxMatchingSection;
    @FXML private Label lblMatchTitle;
    @FXML private Button btnSendAlerts;
    @FXML private Button btnFulfillRequest;

    // Matches Table
    @FXML private TableView<MatchingService.MatchResult> tblMatches;
    @FXML private TableColumn<MatchingService.MatchResult, String> colMatchName;
    @FXML private TableColumn<MatchingService.MatchResult, String> colMatchBlood;
    @FXML private TableColumn<MatchingService.MatchResult, String> colMatchDistance;
    @FXML private TableColumn<MatchingService.MatchResult, String> colMatchContact;

    private Hospital currentHospital;
    private BloodRequest selectedRequest;
    private List<MatchingService.MatchResult> currentMatches;

    private final BloodRequestDAO requestDAO = new BloodRequestDAO();
    private final MatchingService matchingService = new MatchingService();

    @FXML
    public void initialize() {
        // Initialize Combo Boxes
        for (BloodGroup bg : BloodGroup.values()) {
            cmbReqBloodGroup.getItems().add(bg.getDisplayName());
        }
        for (EmergencyLevel el : EmergencyLevel.values()) {
            cmbReqUrgency.getItems().add(el.getDisplayName());
        }
        if (!cmbReqBloodGroup.getItems().isEmpty()) cmbReqBloodGroup.setValue(cmbReqBloodGroup.getItems().get(0));
        if (!cmbReqUrgency.getItems().isEmpty()) cmbReqUrgency.setValue(cmbReqUrgency.getItems().get(0));

        // Setup Request Columns
        colReqId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colReqBlood.setCellValueFactory(cellData -> 
            new SimpleStringProperty(cellData.getValue().getBloodGroup().getDisplayName()));
        colReqBags.setCellValueFactory(cellData -> 
            new SimpleIntegerProperty(cellData.getValue().getBagsRequested()).asObject());
        colReqUrgency.setCellValueFactory(cellData -> 
            new SimpleStringProperty(cellData.getValue().getEmergencyLevel().getDisplayName()));
        colReqStatus.setCellValueFactory(cellData -> 
            new SimpleStringProperty(cellData.getValue().getStatus().getDisplayName()));
        colReqDate.setCellValueFactory(cellData -> 
            new SimpleStringProperty(cellData.getValue().getRequestDate().toString()));

        // Setup Match Columns
        colMatchName.setCellValueFactory(cellData -> 
            new SimpleStringProperty(cellData.getValue().getDonor().getName()));
        colMatchBlood.setCellValueFactory(cellData -> 
            new SimpleStringProperty(cellData.getValue().getDonor().getBloodGroup().getDisplayName()));
        colMatchDistance.setCellValueFactory(cellData -> 
            new SimpleStringProperty(cellData.getValue().getFormattedDistance()));
        colMatchContact.setCellValueFactory(cellData -> 
            new SimpleStringProperty(cellData.getValue().getDonor().getContactInfo()));

        // Add selection listener to Request Table
        tblRequests.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            handleRequestSelection(newVal);
        });
    }

    public void setSessionContext(Hospital hospital) {
        this.currentHospital = hospital;
        loadRequests();
    }

    public void loadRequests() {
        if (currentHospital == null) return;
        List<BloodRequest> reqList = requestDAO.getRequestsByHospital(currentHospital.getId());
        tblRequests.setItems(FXCollections.observableArrayList(reqList));
        
        // Deselect and clear matches view
        tblRequests.getSelectionModel().clearSelection();
        handleRequestSelection(null);
    }

    @FXML
    private void handleCreateRequest() {
        lblCreateStatus.setVisible(false);

        String bgName = cmbReqBloodGroup.getValue();
        String bagsStr = txtReqBags.getText();
        String urgencyName = cmbReqUrgency.getValue();

        if (ValidationUtil.isEmpty(bagsStr)) {
            showError("Enter amount of bags.");
            return;
        }

        int bags;
        try {
            bags = Integer.parseInt(bagsStr.trim());
            if (!ValidationUtil.isPositive(bags)) {
                showError("Bags must be greater than 0.");
                return;
            }
        } catch (NumberFormatException e) {
            showError("Enter a valid integer.");
            return;
        }

        BloodGroup bloodGroup = BloodGroup.fromDisplayName(bgName);
        EmergencyLevel emergencyLevel = EmergencyLevel.fromDisplayName(urgencyName);

        BloodRequest req = new BloodRequest(0, currentHospital.getId(), bloodGroup, bags, emergencyLevel, RequestStatus.PENDING, LocalDate.now());
        boolean success = requestDAO.createRequest(req);

        if (success) {
            showSuccess("Request posted successfully!");
            txtReqBags.clear();
            loadRequests();
        } else {
            showError("Failed to post request.");
        }
    }

    private void handleRequestSelection(BloodRequest req) {
        this.selectedRequest = req;
        tblMatches.getItems().clear();

        if (req == null) {
            lblMatchTitle.setText("Select a request to run Proximity Match");
            btnSendAlerts.setVisible(false);
            btnFulfillRequest.setVisible(false);
            return;
        }

        lblMatchTitle.setText(String.format("Matches for Request #%d: %s (%d bags)", 
                req.getId(), req.getBloodGroup().getDisplayName(), req.getBagsRequested()));

        // Run proximity and eligibility matching query
        currentMatches = matchingService.findMatches(req);
        tblMatches.setItems(FXCollections.observableArrayList(currentMatches));

        // Show/hide action buttons depending on request state
        if (req.getStatus() == RequestStatus.PENDING) {
            btnFulfillRequest.setVisible(true);
            
            // Only alert if there are matching compatible donors
            if (!currentMatches.isEmpty()) {
                btnSendAlerts.setVisible(true);
                btnSendAlerts.setText(String.format("ALERT %d MATCHED DONORS", currentMatches.size()));
            } else {
                btnSendAlerts.setVisible(false);
            }
        } else if (req.getStatus() == RequestStatus.MATCHED) {
            btnSendAlerts.setVisible(false);
            btnFulfillRequest.setVisible(true);
        } else {
            btnSendAlerts.setVisible(false);
            btnFulfillRequest.setVisible(false);
        }
    }

    @FXML
    private void handleSendAlerts() {
        if (selectedRequest == null || currentMatches == null || currentMatches.isEmpty()) return;

        boolean ok = matchingService.notifyMatches(selectedRequest, currentMatches);
        if (ok) {
            // Reload requests to see status change to MATCHED
            loadRequests();
            // Select the request again to update match details view
            selectRequestById(selectedRequest.getId());
        }
    }

    @FXML
    private void handleFulfillRequest() {
        if (selectedRequest == null) return;

        boolean ok = requestDAO.updateRequestStatus(selectedRequest.getId(), RequestStatus.FULFILLED);
        if (ok) {
            loadRequests();
        }
    }

    private void selectRequestById(int id) {
        for (BloodRequest r : tblRequests.getItems()) {
            if (r.getId() == id) {
                tblRequests.getSelectionModel().select(r);
                break;
            }
        }
    }

    private void showError(String msg) {
        lblCreateStatus.setStyle("-fx-text-fill: #ff4d6d; -fx-font-weight: bold;");
        lblCreateStatus.setText(msg);
        lblCreateStatus.setVisible(true);
    }

    private void showSuccess(String msg) {
        lblCreateStatus.setStyle("-fx-text-fill: #4cc9f0; -fx-font-weight: bold;");
        lblCreateStatus.setText(msg);
        lblCreateStatus.setVisible(true);
    }
}
