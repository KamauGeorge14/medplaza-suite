package com.medplaza.suite.fx;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

public class MedPlazaSuiteFXApplication extends Application {

    private static Stage primaryStage;
    private static final String CSS_PATH = "styles.css";

    @Override
    public void start(Stage stage) throws IOException {
        primaryStage = stage;
        primaryStage.setTitle("MedPlaza Suite — Medical Clinic Management");
        primaryStage.setMinWidth(900);
        primaryStage.setMinHeight(600);
        showLoginView();
        primaryStage.show();
    }

    public static void showLoginView() throws IOException {
        FXMLLoader loader = new FXMLLoader(
                MedPlazaSuiteFXApplication.class.getResource("login-view.fxml"));
        Scene scene = new Scene(loader.load(), 960, 620);
        applyStylesheet(scene);
        SessionManager.getInstance().clearSession();
        primaryStage.setScene(scene);
        primaryStage.setResizable(false);
        primaryStage.centerOnScreen();
    }

    public static void showDashboardView() throws IOException {
        FXMLLoader loader = new FXMLLoader(
                MedPlazaSuiteFXApplication.class.getResource("dashboard-view.fxml"));
        Scene scene = new Scene(loader.load(), 1280, 800);
        applyStylesheet(scene);
        primaryStage.setScene(scene);
        primaryStage.setResizable(true);
        primaryStage.setMaximized(false);
        primaryStage.centerOnScreen();
    }

    private static void applyStylesheet(Scene scene) {
        String css = MedPlazaSuiteFXApplication.class
                .getResource(CSS_PATH).toExternalForm();
        scene.getStylesheets().add(css);
    }

    public static Stage getPrimaryStage() {
        return primaryStage;
    }

    public static void main(String[] args) {
        launch();
    }
}
