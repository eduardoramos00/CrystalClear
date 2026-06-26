package pt.ipp.isep.dei.ui.gui;

import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.Separator;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import pt.ipp.isep.dei.domain.notification.Notification;
import pt.ipp.isep.dei.domain.user.User;
import pt.ipp.isep.dei.repository.Repositories;

import java.net.URL;
import java.util.List;
import java.util.ResourceBundle;

public class MyNotificationsFXController implements Initializable {

    @FXML private VBox   notifContainer;
    @FXML private VBox   emptyState;
    @FXML private Label  lblSubtitle;
    @FXML private Button btnMarkAll;
    @FXML private Button btnClearAll;

    private User currentUser;

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        currentUser = SessionManager.getInstance().getCurrentUser();
        refresh();
    }

    @FXML
    private void handleMarkAllRead() {
        if (currentUser == null) return;
        Repositories.getInstance().getNotificationRepository()
                .findByUser(currentUser).forEach(Notification::markAsRead);
        refresh();
    }

    @FXML
    private void handleClearAll() {
        if (currentUser == null) return;
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
                "Remove all your notifications? This cannot be undone.",
                ButtonType.OK, ButtonType.CANCEL);
        confirm.setHeaderText("Clear all notifications");
        confirm.showAndWait().ifPresent(answer -> {
            if (answer == ButtonType.OK) {
                Repositories.getInstance().getNotificationRepository()
                        .deleteByUser(currentUser);
                refresh();
            }
        });
    }

    private void refresh() {
        notifContainer.getChildren().clear();
        if (currentUser == null) return;

        List<Notification> notifications = Repositories.getInstance()
                .getNotificationRepository().findByUser(currentUser);

        long unread = notifications.stream().filter(n -> !n.isRead()).count();

        if (notifications.isEmpty()) {
            emptyState.setManaged(true);
            emptyState.setVisible(true);
            btnMarkAll.setDisable(true);
            btnClearAll.setDisable(true);
            lblSubtitle.setText("No notifications yet");
            return;
        }

        emptyState.setManaged(false);
        emptyState.setVisible(false);
        btnMarkAll.setDisable(unread == 0);
        btnClearAll.setDisable(false);
        lblSubtitle.setText(unread > 0
                ? unread + " unread notification" + (unread == 1 ? "" : "s")
                : "All notifications read");

        for (Notification n : notifications) {
            notifContainer.getChildren().add(buildCard(n));
        }
    }

    private VBox buildCard(Notification n) {
        boolean valid  = n.getType() == Notification.Type.COMPLAINT_VALID
                      || n.getType() == Notification.Type.DECLARATION_VALIDATED;
        boolean unread = !n.isRead();

        // ── Colours ───────────────────────────────────────────────────────────
        String accentColor  = valid ? "#16a34a" : "#dc2626";
        String accentBorder = valid ? "#86efac" : "#fca5a5";
        String badgeBg      = valid ? "#dcfce7" : "#fee2e2";
        String badgeText    = valid ? "#15803d" : "#b91c1c";
        String icon         = valid ? "✓" : "✗";
        String cardBg       = unread ? "#ffffff" : "#f8fafc";
        String titleWeight  = unread ? "700" : "500";
        String titleColor   = unread ? "#0f172a" : "#334155";

        // ── Badge ─────────────────────────────────────────────────────────────
        Label badge = new Label(icon);
        badge.setStyle(
                "-fx-background-color:" + badgeBg + ";"
                + "-fx-text-fill:" + badgeText + ";"
                + "-fx-font-size:16px;"
                + "-fx-font-weight:700;"
                + "-fx-min-width:40px;-fx-min-height:40px;"
                + "-fx-max-width:40px;-fx-max-height:40px;"
                + "-fx-alignment:center;"
                + "-fx-background-radius:20;");

        // ── Title + message ───────────────────────────────────────────────────
        Label lblTitle = new Label(n.getTitle());
        lblTitle.setStyle("-fx-font-size:14px;-fx-font-weight:" + titleWeight
                + ";-fx-text-fill:" + titleColor + ";");
        lblTitle.setWrapText(true);

        Label lblMessage = new Label(n.getMessage());
        lblMessage.setStyle("-fx-font-size:12px;-fx-text-fill:#64748b;");
        lblMessage.setWrapText(true);

        Label lblDate = new Label(n.getCreatedAt() != null ? n.getCreatedAt().toString() : "");
        lblDate.setStyle("-fx-font-size:11px;-fx-text-fill:#94a3b8;");

        VBox content = new VBox(4, lblTitle, lblMessage, lblDate);
        content.setAlignment(Pos.TOP_LEFT);
        HBox.setHgrow(content, Priority.ALWAYS);

        // ── Unread dot ────────────────────────────────────────────────────────
        Label dot = new Label("●");
        dot.setStyle("-fx-font-size:10px;-fx-text-fill:" + accentColor + ";");
        dot.setVisible(unread);
        dot.setManaged(unread);

        // ── Dismiss button ────────────────────────────────────────────────────
        Button btnDismiss = new Button("✕");
        btnDismiss.setStyle(
                "-fx-background-color:transparent;"
                + "-fx-text-fill:#94a3b8;"
                + "-fx-font-size:13px;"
                + "-fx-padding:2 8 2 8;"
                + "-fx-cursor:hand;");
        btnDismiss.setOnAction(e -> {
            Repositories.getInstance().getNotificationRepository().delete(n);
            refresh();
        });
        // keep the click from also reaching the card (which marks it as read)
        btnDismiss.setOnMouseClicked(javafx.event.Event::consume);

        // ── Header row ────────────────────────────────────────────────────────
        HBox header = new HBox(14, badge, content, dot, btnDismiss);
        header.setAlignment(Pos.CENTER_LEFT);
        header.setPadding(new Insets(16, 20, n.getDetailLines().isEmpty() ? 16 : 8, 20));

        // ── Comment/detail lines ──────────────────────────────────────────────
        VBox detailBox = null;
        if (!n.getDetailLines().isEmpty()) {
            detailBox = new VBox(4);
            detailBox.setPadding(new Insets(0, 20, 14, 74)); // 74 = badge(40)+gap(14)+left(20)
            detailBox.setStyle(
                    "-fx-background-color:transparent;");

            Separator sep = new Separator();
            sep.setStyle("-fx-opacity:0.3;");
            detailBox.getChildren().add(sep);

            for (String line : n.getDetailLines()) {
                Label lbl = new Label("• " + line);
                lbl.setStyle("-fx-font-size:12px;-fx-text-fill:"
                        + (valid ? "#15803d" : "#b91c1c")
                        + ";-fx-wrap-text:true;");
                lbl.setWrapText(true);
                detailBox.getChildren().add(lbl);
            }
        }

        // ── Card VBox ─────────────────────────────────────────────────────────
        VBox card = new VBox();
        card.setStyle(
                "-fx-background-color:" + cardBg + ";"
                + "-fx-background-radius:10;"
                + "-fx-border-color:" + (unread ? accentBorder : "#e2e8f0") + ";"
                + "-fx-border-width:1;"
                + "-fx-border-radius:10;"
                + (unread ? "-fx-effect:dropshadow(gaussian,rgba(0,0,0,0.06),8,0,0,2);" : "")
                + "-fx-cursor:hand;");
        card.getChildren().add(header);
        if (detailBox != null) card.getChildren().add(detailBox);

        card.setOnMouseClicked(e -> { n.markAsRead(); refresh(); });
        card.setOnMouseEntered(e -> card.setStyle(card.getStyle()
                .replace("-fx-background-color:" + cardBg, "-fx-background-color:#eff6ff")));
        card.setOnMouseExited(e -> card.setStyle(card.getStyle()
                .replace("-fx-background-color:#eff6ff", "-fx-background-color:" + cardBg)));

        return card;
    }
}
