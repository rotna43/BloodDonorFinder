package com.bloodfinder;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

public class Main extends Application {
    private static Stage primaryStage;

    @Override
    public void start(Stage stage) throws IOException {
        primaryStage = stage;
        primaryStage.setTitle("BloodDonorFinder - Core Match Network");
        showLoginView();
    }

    public static void showLoginView() throws IOException {
        Parent root = FXMLLoader.load(Main.class.getResource("/fxml/login.fxml"));
        Scene scene = new Scene(root);
        scene.getStylesheets().add(Main.class.getResource("/css/app.css").toExternalForm());
        primaryStage.setScene(scene);
        primaryStage.setResizable(false);
        primaryStage.show();
    }

    public static void showDashboardView(Object sessionUser, String role) throws IOException {
        FXMLLoader loader = new FXMLLoader(Main.class.getResource("/fxml/dashboard.fxml"));
        Parent root = loader.load();
        
        com.bloodfinder.controller.DashboardController controller = loader.getController();
        controller.initializeSession(sessionUser, role);

        Scene scene = new Scene(root);
        scene.getStylesheets().add(Main.class.getResource("/css/app.css").toExternalForm());
        primaryStage.setScene(scene);
        primaryStage.setResizable(true);
        primaryStage.setMinWidth(1000);
        primaryStage.setMinHeight(650);
        primaryStage.centerOnScreen();
        primaryStage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
