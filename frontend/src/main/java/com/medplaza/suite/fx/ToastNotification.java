package com.medplaza.suite.fx;

import javafx.animation.*;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;
import javafx.util.Duration;

/**
 * Animated toast notification that slides in from the bottom-right,
 * stays for 3 seconds, then fades out.
 */
public class ToastNotification {

    public enum Type { SUCCESS, ERROR, INFO, WARNING }

    /**
     * Show a toast on the given stage.
     */
    public static void show(Stage owner, String message, Type type) {
        Platform.runLater(() -> {
            // ── Build toast ──────────────────────────────────────────────
            Label icon  = new Label(iconFor(type));
            Label text  = new Label(message);
            icon.setStyle("-fx-font-size: 16px; -fx-padding: 0 8 0 0;");
            text.setStyle("-fx-text-fill: #E8EDF2; -fx-font-size: 13px; -fx-wrap-text: true; -fx-max-width: 300;");

            HBox box = new HBox(icon, text);
            box.setAlignment(Pos.CENTER_LEFT);
            box.setPadding(new Insets(14, 18, 14, 18));
            box.setSpacing(4);
            box.setMaxWidth(360);
            box.setStyle(
                "-fx-background-color: " + bgFor(type) + ";" +
                "-fx-border-color: " + borderFor(type) + ";" +
                "-fx-border-width: 1;" +
                "-fx-border-radius: 10;" +
                "-fx-background-radius: 10;" +
                "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.55), 18, 0, 0, 6);"
            );
            icon.setStyle("-fx-font-size: 16px; -fx-text-fill: " + borderFor(type) + "; -fx-padding: 0 8 0 0;");

            // ── Overlay on root scene ────────────────────────────────────
            StackPane.setAlignment(box, Pos.BOTTOM_RIGHT);
            StackPane.setMargin(box, new Insets(0, 24, 24, 0));
            StackPane root = (StackPane) owner.getScene().getRoot();
            root.getChildren().add(box);

            // ── Slide in from bottom ─────────────────────────────────────
            box.setTranslateY(80);
            box.setOpacity(0);

            Timeline slideIn = new Timeline(
                new KeyFrame(Duration.ZERO,
                    new KeyValue(box.translateYProperty(), 80),
                    new KeyValue(box.opacityProperty(), 0)),
                new KeyFrame(Duration.millis(300),
                    new KeyValue(box.translateYProperty(), 0, Interpolator.EASE_OUT),
                    new KeyValue(box.opacityProperty(), 1))
            );

            // ── Fade out after 3s ────────────────────────────────────────
            FadeTransition fadeOut = new FadeTransition(Duration.millis(400), box);
            fadeOut.setFromValue(1.0);
            fadeOut.setToValue(0.0);
            fadeOut.setDelay(Duration.seconds(3));
            fadeOut.setOnFinished(e -> root.getChildren().remove(box));

            slideIn.setOnFinished(e -> fadeOut.play());
            slideIn.play();
        });
    }

    public static void success(Stage owner, String message) { show(owner, message, Type.SUCCESS); }
    public static void error(Stage owner, String message)   { show(owner, message, Type.ERROR); }
    public static void info(Stage owner, String message)    { show(owner, message, Type.INFO); }
    public static void warning(Stage owner, String message) { show(owner, message, Type.WARNING); }

    private static String iconFor(Type t) {
        return switch (t) {
            case SUCCESS -> "✅";
            case ERROR   -> "❌";
            case WARNING -> "⚠️";
            case INFO    -> "ℹ️";
        };
    }
    private static String bgFor(Type t) {
        return switch (t) {
            case SUCCESS -> "#0F2A1A";
            case ERROR   -> "#2A0F0F";
            case WARNING -> "#2A1E0F";
            case INFO    -> "#0F1E2E";
        };
    }
    private static String borderFor(Type t) {
        return switch (t) {
            case SUCCESS -> "#2ED573";
            case ERROR   -> "#FF4757";
            case WARNING -> "#FFA502";
            case INFO    -> "#00C9A7";
        };
    }
}
