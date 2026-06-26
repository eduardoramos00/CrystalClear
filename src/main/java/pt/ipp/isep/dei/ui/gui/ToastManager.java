package pt.ipp.isep.dei.ui.gui;

import javafx.animation.FadeTransition;
import javafx.animation.PauseTransition;
import javafx.animation.SequentialTransition;
import javafx.animation.TranslateTransition;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.stage.Stage;
import javafx.stage.StageStyle;
import javafx.util.Duration;

import java.util.concurrent.atomic.AtomicInteger;

public final class ToastManager {

    public enum Type { SUCCESS, ERROR, INFO, WARNING }

    private static final AtomicInteger activeCount = new AtomicInteger(0);
    private static final double TOAST_WIDTH  = 340;
    private static final double TOAST_HEIGHT = 72;
    private static final double MARGIN_RIGHT = 20;
    private static final double MARGIN_TOP   = 20;
    private static final double STACK_GAP    = 80;

    private ToastManager() {}

    public static void show(Node anchor, String message, Type type) {
        if (anchor == null || anchor.getScene() == null) return;
        Stage owner = (Stage) anchor.getScene().getWindow();
        show(owner, message, type);
    }

    public static void show(Stage owner, String message, Type type) {
        if (owner == null) return;

        int slot = activeCount.getAndIncrement();

        Stage toast = new Stage(StageStyle.TRANSPARENT);
        toast.initOwner(owner);
        toast.setAlwaysOnTop(true);
        toast.setResizable(false);

        VBox card = buildCard(message, type);
        Scene scene = new Scene(card, TOAST_WIDTH, TOAST_HEIGHT);
        scene.setFill(Color.TRANSPARENT);
        scene.getStylesheets().add(
                ToastManager.class.getResource("/pt/ipp/isep/dei/ui/gui/styles.css").toExternalForm());
        toast.setScene(scene);

        double x = owner.getX() + owner.getWidth() - TOAST_WIDTH - MARGIN_RIGHT;
        double y = owner.getY() + MARGIN_TOP + slot * STACK_GAP;
        toast.setX(x);
        toast.setY(y);

        // start off-screen to the right
        card.setTranslateX(TOAST_WIDTH + 20);
        card.setOpacity(0);

        toast.show();

        // slide in + fade in
        TranslateTransition slideIn = new TranslateTransition(Duration.millis(220), card);
        slideIn.setToX(0);
        FadeTransition fadeIn = new FadeTransition(Duration.millis(220), card);
        fadeIn.setToValue(1);
        slideIn.play();
        fadeIn.play();

        // hold, then fade out
        PauseTransition hold = new PauseTransition(Duration.millis(3200));
        FadeTransition fadeOut = new FadeTransition(Duration.millis(280), card);
        fadeOut.setToValue(0);
        SequentialTransition exit = new SequentialTransition(hold, fadeOut);
        exit.setOnFinished(e -> {
            toast.close();
            activeCount.decrementAndGet();
        });
        exit.play();
    }

    private static VBox buildCard(String message, Type type) {
        String accent = switch (type) {
            case SUCCESS -> "#16a34a";
            case ERROR   -> "#dc2626";
            case WARNING -> "#D97706";
            case INFO    -> "#2563EB";
        };
        String icon = switch (type) {
            case SUCCESS -> "✓";
            case ERROR   -> "✕";
            case WARNING -> "!";
            case INFO    -> "i";
        };
        String title = switch (type) {
            case SUCCESS -> "Success";
            case ERROR   -> "Error";
            case WARNING -> "Warning";
            case INFO    -> "Info";
        };

        // Icon badge
        Label iconLbl = new Label(icon);
        iconLbl.setStyle(
            "-fx-font-size: 11px; -fx-font-weight: bold; -fx-text-fill: white;" +
            "-fx-background-color: " + accent + ";" +
            "-fx-background-radius: 50%; -fx-min-width: 22px; -fx-min-height: 22px;" +
            "-fx-max-width: 22px; -fx-max-height: 22px; -fx-alignment: center;");

        // Text block
        Label titleLbl = new Label(title);
        titleLbl.setStyle("-fx-font-size: 12px; -fx-font-weight: 700; -fx-text-fill: #0f172a;");

        Label msgLbl = new Label(message);
        msgLbl.setStyle("-fx-font-size: 12px; -fx-text-fill: #64748b;");
        msgLbl.setWrapText(true);
        msgLbl.setMaxWidth(260);

        VBox textBlock = new VBox(2, titleLbl, msgLbl);
        textBlock.setAlignment(Pos.CENTER_LEFT);

        HBox row = new HBox(12, iconLbl, textBlock);
        row.setAlignment(Pos.CENTER_LEFT);
        HBox.setMargin(iconLbl, new Insets(0));

        VBox card = new VBox(row);
        card.setAlignment(Pos.CENTER_LEFT);
        card.setPadding(new Insets(14, 18, 14, 16));
        card.setStyle(
            "-fx-background-color: white;" +
            "-fx-background-radius: 8;" +
            "-fx-border-color: " + accent + " transparent transparent transparent;" +
            "-fx-border-width: 0 0 0 3;" +
            "-fx-border-radius: 8;" +
            "-fx-effect: dropshadow(gaussian, rgba(15,23,42,0.14), 16, 0, 0, 4);");
        card.setPrefWidth(TOAST_WIDTH);
        card.setMinHeight(TOAST_HEIGHT);

        return card;
    }
}
