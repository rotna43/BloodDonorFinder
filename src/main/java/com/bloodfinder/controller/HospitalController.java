package com.bloodfinder.controller;

import com.bloodfinder.dao.HospitalDAO;
import com.bloodfinder.model.Hospital;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;

import java.util.List;

public class HospitalController {

    @FXML private TableView<Hospital> tblHospitals;
    @FXML private TableColumn<Hospital, Integer> colId;
    @FXML private TableColumn<Hospital, String> colName;
    @FXML private TableColumn<Hospital, String> colAddress;
    @FXML private TableColumn<Hospital, String> colContact;
    @FXML private TableColumn<Hospital, String> colCoords;

    private final HospitalDAO hospitalDAO = new HospitalDAO();

    @FXML
    public void initialize() {
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colName.setCellValueFactory(new PropertyValueFactory<>("name"));
        colAddress.setCellValueFactory(new PropertyValueFactory<>("address"));
        colContact.setCellValueFactory(new PropertyValueFactory<>("contactInfo"));
        
        colCoords.setCellValueFactory(cellData -> {
            Hospital h = cellData.getValue();
            return new SimpleStringProperty(String.format("(%.4f, %.4f)", h.getLatitude(), h.getLongitude()));
        });

        loadHospitalsData();
    }

    public void loadHospitalsData() {
        List<Hospital> hospitalsList = hospitalDAO.getAllHospitals();
        tblHospitals.setItems(FXCollections.observableArrayList(hospitalsList));
    }
}
