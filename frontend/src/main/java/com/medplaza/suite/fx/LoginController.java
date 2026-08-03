package com.medplaza.suite.fx;

import com.medplaza.suite.dto.LoginRequest;
import javafx.application.Platform;
import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

import java.util.Map;

public class LoginController {

    @FXML private TextField     usernameField;
    @FXML private PasswordField passwordField;
    @FXML private Label         messageLabel;
    @FXML private Button        loginButton;

    @FXML
    protected void handleLogin() {
        String email    = usernameField.getText().trim();
        String password = passwordField.getText();

        if (email.isEmpty() || password.isEmpty()) {
            showMessage("Please enter your email and password.", false);
            return;
        }

        loginButton.setDisable(true);
        loginButton.setText("Signing in…");
        hideMessage();

        LoginRequest request = new LoginRequest();
        request.setEmail(email);
        request.setPassword(password);

        // Return the full response Map so we can grab role + token together
        Task<Map<String, Object>> loginTask = new Task<>() {
            @Override
            protected Map<String, Object> call() throws Exception {
                return ApiService.login(request);
            }
        };

        loginTask.setOnSucceeded(e -> {
            Map<String, Object> resp = loginTask.getValue();

            boolean success = resp != null && Boolean.TRUE.equals(resp.get("success"));
            String  token   = resp != null ? (String) resp.get("token") : null;

            if (success && token != null && !token.isEmpty()) {

                // ── Populate session from the response body directly ──────────
                SessionManager session = SessionManager.getInstance();
                session.setToken(token);

                String respEmail = (String) resp.get("email");
                String role      = (String) resp.get("role");
                Object doctorIdObj = resp.get("doctorId");

                session.setUserEmail(respEmail != null ? respEmail : email);
                session.setUserName(respEmail != null
                        ? respEmail.split("@")[0]
                        : email.split("@")[0]);
                session.setUserRole(role != null ? role : "USER");
                if (doctorIdObj instanceof Number) {
                    session.setDoctorId(((Number) doctorIdObj).longValue());
                }

                System.out.println("✅ Logged in — role=" + session.getUserRole()
                        + "  email=" + session.getUserEmail());

                try {
                    MedPlazaSuiteFXApplication.showDashboardView();
                } catch (Exception ex) {
                    ex.printStackTrace();
                    Throwable cause = ex.getCause() != null ? ex.getCause() : ex;
                    showMessage("Error loading dashboard: " + cause.getMessage(), false);
                    resetButton();
                }

            } else {
                String msg = resp != null ? (String) resp.get("message") : null;
                showMessage(msg != null && !msg.isEmpty()
                        ? msg
                        : "Invalid email or password. Please try again.", false);
                resetButton();
            }
        });

        loginTask.setOnFailed(e -> {
            Throwable ex = loginTask.getException();
            String msg = ex != null ? ex.getMessage() : "Unknown error";
            if (msg != null && msg.contains("Connection refused")) {
                showMessage("Cannot connect to server. Is the backend running?", false);
            } else {
                showMessage("Connection error: " + msg, false);
            }
            resetButton();
        });

        new Thread(loginTask, "login-thread").start();
    }

    // ── Helpers ──────────────────────────────────────────────────────────────

    private void showMessage(String text, boolean ok) {
        Platform.runLater(() -> {
            messageLabel.setText(text);
            messageLabel.getStyleClass().setAll(ok ? "login-message-ok" : "login-message-err");
            messageLabel.setVisible(true);
            messageLabel.setManaged(true);
        });
    }

    private void hideMessage() {
        messageLabel.setVisible(false);
        messageLabel.setManaged(false);
    }

    private void resetButton() {
        Platform.runLater(() -> {
            loginButton.setDisable(false);
            loginButton.setText("Sign In");
        });
    }
}
