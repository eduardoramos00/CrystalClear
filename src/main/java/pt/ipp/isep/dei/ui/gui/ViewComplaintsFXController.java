package pt.ipp.isep.dei.ui.gui;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.stage.Modality;
import javafx.stage.Stage;
import pt.ipp.isep.dei.controller.ComplaintAssessmentController;
import pt.ipp.isep.dei.controller.ConsultComplaintsController;
import pt.ipp.isep.dei.domain.complaint.Complaint;
import pt.ipp.isep.dei.domain.enums.ComplaintAssessmentResult;
import pt.ipp.isep.dei.domain.enums.ComplaintStatus;
import pt.ipp.isep.dei.domain.mandate.Mandate;
import pt.ipp.isep.dei.domain.user.EthicsCommitteeMember;
import pt.ipp.isep.dei.domain.user.PoliticalAgent;
import pt.ipp.isep.dei.domain.user.User;
import pt.ipp.isep.dei.repository.Repositories;
import pt.ipp.isep.dei.service.email.EmailServiceFactory;

import java.awt.Desktop;
import java.io.*;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;
import java.util.ResourceBundle;

public class ViewComplaintsFXController implements Initializable {

    @FXML private TableView<Complaint>          tblComplaints;
    @FXML private TableColumn<Complaint, String> colCitizen;
    @FXML private TableColumn<Complaint, String> colCategory;
    @FXML private TableColumn<Complaint, String> colDate;
    @FXML private TableColumn<Complaint, String> colStatus;
    @FXML private Label lblCount;

    @FXML private VBox       emptyState;
    @FXML private ScrollPane detailPane;

    @FXML private Label detCitizen;
    @FXML private Label detCategory;
    @FXML private Label detDate;
    @FXML private Label detSubmittedAt;
    @FXML private Label detStatus;
    @FXML private ListView<String> lvMandates;
    @FXML private TextArea detDescription;
    @FXML private Label detRefNote;

    @FXML private HBox  attachmentInfoBar;
    @FXML private Label lblAttachIcon;
    @FXML private Label lblAttachFile;
    @FXML private Button btnViewAttachment;

    @FXML private VBox  assessedBox;
    @FXML private Label detAssResult;
    @FXML private Label detAssReason;
    @FXML private Label detAssessor;
    @FXML private Label detAssessedAt;

    @FXML private VBox      assessForm;
    @FXML private VBox      reasonBox;
    @FXML private TextField tfReason;

    private ConsultComplaintsController  consultCtrl;
    private ComplaintAssessmentController assessCtrl;
    private Complaint selectedComplaint;

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        consultCtrl = new ConsultComplaintsController(
                Repositories.getInstance().getComplaintRepository(),
                Repositories.getInstance().getUserRepository());

        User user = SessionManager.getInstance().getCurrentUser();
        if (user instanceof EthicsCommitteeMember) {
            assessCtrl = new ComplaintAssessmentController(
                    Repositories.getInstance().getComplaintRepository(),
                    (EthicsCommitteeMember) user,
                    Repositories.getInstance().getNotificationRepository(),
                    EmailServiceFactory.create());
        }

        colCitizen.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getSubmittedBy() != null ? c.getValue().getSubmittedBy().getName() : "?"));
        colCategory.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getCategory() != null ? c.getValue().getCategory().name() : "—"));
        colDate.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getSubmittedAt() != null ? c.getValue().getSubmittedAt().toString() : "—"));
        colStatus.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getStatus() != null ? c.getValue().getStatus().name() : "—"));

        tblComplaints.getSelectionModel().selectedItemProperty().addListener(
                (obs, old, sel) -> onSelect(sel));

        loadData();
    }

    @FXML private void handleRefresh() { loadData(); hideDetail(); }

    @FXML
    private void handleViewAttachment() {
        if (selectedComplaint == null || selectedComplaint.getAttachment() == null) return;
        String path = selectedComplaint.getAttachment();
        File file = new File(path);
        if (!file.exists()) {
            showFeedback("Attachment file not found: " + path, false);
            return;
        }
        String ext = path.contains(".") ? path.substring(path.lastIndexOf('.') + 1).toLowerCase() : "";
        if (List.of("jpg","jpeg","png","gif","bmp").contains(ext)) {
            openImageModal(file);
        } else {
            try {
                if (Desktop.isDesktopSupported()) Desktop.getDesktop().open(file);
            } catch (IOException e) {
                showFeedback("Cannot open file: " + e.getMessage(), false);
            }
        }
    }

    @FXML
    private void handleGenerateReport() {
        if (selectedComplaint == null) return;
        try {
            Path tmp = Files.createTempFile("complaint_report_", ".html");
            try (BufferedWriter w = Files.newBufferedWriter(tmp, StandardCharsets.UTF_8)) {
                w.write(buildHtmlReport(selectedComplaint));
            }
            if (Desktop.isDesktopSupported()) Desktop.getDesktop().browse(tmp.toUri());
            showFeedback("Report opened in browser. Use browser Print → Save as PDF.", true);
        } catch (Exception e) {
            showFeedback("Error generating report: " + e.getMessage(), false);
        }
    }

    @FXML
    private void handleMarkValid() {
        if (assessCtrl == null || selectedComplaint == null) return;
        try {
            int idx = assessCtrl.getNonClosedComplaints().indexOf(selectedComplaint);
            if (idx < 0) { showFeedback("Complaint already assessed.", false); return; }
            assessCtrl.selectComplaint(idx);
            assessCtrl.assess(ComplaintAssessmentResult.VALID, null);
            showFeedback("Complaint assessed as VALID and closed.", true);
            loadData(); hideDetail();
        } catch (Exception e) { showFeedback("Error: " + e.getMessage(), false); }
    }

    @FXML private void handleMarkInvalid() {
        reasonBox.setManaged(true);
        reasonBox.setVisible(true);
    }

    @FXML
    private void handleConfirmInvalid() {
        String reason = tfReason.getText().trim();
        if (reason.isEmpty()) { showFeedback("Reason is mandatory (BR26).", false); return; }
        if (assessCtrl == null || selectedComplaint == null) return;
        try {
            int idx = assessCtrl.getNonClosedComplaints().indexOf(selectedComplaint);
            if (idx < 0) { showFeedback("Complaint already assessed.", false); return; }
            assessCtrl.selectComplaint(idx);
            assessCtrl.assess(ComplaintAssessmentResult.INVALID, reason);
            showFeedback("Complaint assessed as INVALID and closed.", true);
            loadData(); hideDetail();
        } catch (Exception e) { showFeedback("Error: " + e.getMessage(), false); }
    }

    @FXML private void handleCancelAssess() {
        reasonBox.setManaged(false);
        reasonBox.setVisible(false);
        tfReason.clear();
    }

    // ── Internals ────────────────────────────────────────────────────────────

    private void loadData() {
        List<Complaint> list = consultCtrl.getAllComplaints();
        tblComplaints.setItems(FXCollections.observableArrayList(list));
        lblCount.setText(list.size() + " complaint(s)");
    }

    private void onSelect(Complaint c) {
        if (c == null) { hideDetail(); return; }
        selectedComplaint = c;

        detCitizen.setText(c.getSubmittedBy() != null ? c.getSubmittedBy().getName() : "?");
        detCategory.setText(c.getCategory() != null ? c.getCategory().name() : "—");
        detDate.setText(c.getComplaintDate() != null ? c.getComplaintDate().toString() : "—");
        detSubmittedAt.setText(c.getSubmittedAt() != null ? c.getSubmittedAt().toString() : "—");
        detStatus.setText(c.getStatus() != null ? c.getStatus().name() : "—");
        applyStatusColor(detStatus, c.getStatus());

        lvMandates.getItems().clear();
        for (Mandate m : c.getMandates()) {
            PoliticalAgent agent = consultCtrl.findAgentFor(m);
            String aname = agent != null ? agent.getName() : "?";
            String end = m.getEndDate() != null ? m.getEndDate().toString() : "ongoing";
            lvMandates.getItems().add(aname + "  |  " + m.getPoliticalRole() + "  (" + m.getStartDate() + " → " + end + ")");
        }

        detDescription.setText(c.getDescription());
        detRefNote.setText(c.getReferenceNote() != null ? "Ref note: " + c.getReferenceNote() : "");
        detRefNote.setManaged(c.getReferenceNote() != null);

        if (c.getAttachment() != null) {
            String path = c.getAttachment();
            String name = new File(path).getName();
            String ext  = name.contains(".") ? name.substring(name.lastIndexOf('.') + 1).toLowerCase() : "";
            lblAttachIcon.setText(switch (ext) {
                case "jpg","jpeg","png","gif","bmp" -> "🖼";
                case "pdf" -> "📄";
                default -> "📎";
            });
            lblAttachFile.setText(name);
            attachmentInfoBar.setManaged(true);
            attachmentInfoBar.setVisible(true);
            btnViewAttachment.setManaged(true);
            btnViewAttachment.setVisible(true);
        } else {
            attachmentInfoBar.setManaged(false);
            attachmentInfoBar.setVisible(false);
            btnViewAttachment.setManaged(false);
            btnViewAttachment.setVisible(false);
        }

        boolean closed = c.getStatus() == ComplaintStatus.CLOSED;
        if (closed) {
            detAssResult.setText(c.getAssessmentResult() != null ? c.getAssessmentResult().name() : "—");
            applyAssessColor(detAssResult, c.getAssessmentResult());
            detAssReason.setText(c.getAssessmentReason() != null ? c.getAssessmentReason() : "—");
            detAssessor.setText(c.getAssessedBy() != null ? c.getAssessedBy().getName() : "—");
            detAssessedAt.setText(c.getAssessedAt() != null ? c.getAssessedAt().toString() : "—");
            assessedBox.setManaged(true); assessedBox.setVisible(true);
            assessForm.setManaged(false); assessForm.setVisible(false);
        } else if (assessCtrl != null) {
            assessedBox.setManaged(false); assessedBox.setVisible(false);
            assessForm.setManaged(true);  assessForm.setVisible(true);
            reasonBox.setManaged(false);  reasonBox.setVisible(false);
            tfReason.clear();
        } else {
            assessedBox.setManaged(false); assessedBox.setVisible(false);
            assessForm.setManaged(false);  assessForm.setVisible(false);
        }

        hideFeedback();
        emptyState.setManaged(false); emptyState.setVisible(false);
        detailPane.setManaged(true);  detailPane.setVisible(true);
    }

    private void hideDetail() {
        selectedComplaint = null;
        emptyState.setManaged(true);  emptyState.setVisible(true);
        detailPane.setManaged(false); detailPane.setVisible(false);
        hideFeedback();
    }

    // ── Image modal ──────────────────────────────────────────────────────────

    private void openImageModal(File file) {
        try {
            Image image = new Image(file.toURI().toString());
            ImageView iv = new ImageView(image);
            iv.setPreserveRatio(true);
            iv.setFitWidth(Math.min(image.getWidth(), 860));
            iv.setFitHeight(Math.min(image.getHeight(), 620));

            VBox root = new VBox(10);
            root.setAlignment(Pos.CENTER);
            root.setPadding(new Insets(16));
            root.setStyle("-fx-background-color: #0f172a;");

            Label title = new Label(file.getName());
            title.setStyle("-fx-text-fill: #e2e8f0; -fx-font-size: 13px; -fx-font-weight: bold;");

            ScrollPane sp = new ScrollPane(iv);
            sp.setStyle("-fx-background-color: #0f172a; -fx-background: #0f172a;");
            sp.setFitToWidth(true);

            Button btnClose = new Button("Close");
            btnClose.setStyle("-fx-background-color: #1E40AF; -fx-text-fill: white; -fx-padding: 8 24 8 24; -fx-background-radius: 6; -fx-cursor: hand;");

            root.getChildren().addAll(title, sp, btnClose);

            Stage modal = new Stage();
            modal.initModality(Modality.APPLICATION_MODAL);
            modal.setTitle("Attachment — " + file.getName());
            Scene scene = new Scene(root, Math.min(image.getWidth() + 40, 900), Math.min(image.getHeight() + 100, 700));
            modal.setScene(scene);
            btnClose.setOnAction(e -> modal.close());
            modal.show();
        } catch (Exception e) {
            showFeedback("Cannot display image: " + e.getMessage(), false);
        }
    }

    // ── HTML Report ──────────────────────────────────────────────────────────

    private String buildHtmlReport(Complaint c) {
        StringBuilder sb = new StringBuilder();
        String citizen = c.getSubmittedBy() != null ? c.getSubmittedBy().getName() : "?";
        String status  = c.getStatus() != null ? c.getStatus().name() : "—";
        String statusColor = c.getStatus() == ComplaintStatus.CLOSED ? "#15803d" : "#D97706";

        sb.append("<!DOCTYPE html><html lang='en'><head><meta charset='UTF-8'>")
          .append("<title>Complaint Report — ").append(escapeHtml(citizen)).append("</title>")
          .append("<style>")
          .append("body{font-family:'Segoe UI',Helvetica,Arial,sans-serif;background:#f8fafc;color:#0f172a;margin:0;padding:0;}")
          .append(".page{max-width:820px;margin:40px auto;background:white;border-radius:12px;overflow:hidden;box-shadow:0 4px 32px rgba(0,0,0,.10);}")
          .append(".header{background:linear-gradient(135deg,#1e3a8a,#1e293b);color:white;padding:36px 40px;}")
          .append(".header h1{margin:0;font-size:22px;font-weight:700;}")
          .append(".header .sub{font-size:13px;color:#94a3b8;margin-top:6px;}")
          .append(".body{padding:36px 40px;}")
          .append(".section{margin-bottom:28px;}")
          .append(".section-title{font-size:11px;font-weight:700;text-transform:uppercase;letter-spacing:.08em;color:#475569;margin-bottom:12px;border-bottom:1px solid #e2e8f0;padding-bottom:6px;}")
          .append(".grid{display:grid;grid-template-columns:140px 1fr;gap:8px 16px;}")
          .append(".label{font-size:12px;color:#64748b;}")
          .append(".value{font-size:13px;color:#0f172a;font-weight:500;}")
          .append(".badge{display:inline-block;padding:3px 12px;border-radius:12px;font-size:11px;font-weight:700;}")
          .append(".badge-open{background:#fef3c7;color:#92400e;}")
          .append(".badge-closed{background:#dcfce7;color:#15803d;}")
          .append(".description{background:#f8fafc;border-radius:8px;padding:16px;font-size:13px;line-height:1.6;border:1px solid #e2e8f0;}")
          .append(".mandate-item{background:#eff6ff;border-radius:6px;padding:10px 14px;margin-bottom:8px;font-size:13px;border-left:3px solid #1E40AF;}")
          .append(".assessed-box{background:#f0fdf4;border-radius:8px;padding:20px;border:1px solid #86efac;}")
          .append(".assessed-box .section-title{color:#15803d;}")
          .append(".footer{background:#f8fafc;padding:20px 40px;font-size:11px;color:#94a3b8;border-top:1px solid #e2e8f0;}")
          .append("@media print{body{background:white;}.page{box-shadow:none;margin:0;}}")
          .append("</style></head><body>")
          .append("<div class='page'>")
          .append("<div class='header'>")
          .append("<div style='display:flex;align-items:center;gap:14px;'>")
          .append("<div style='background:#1E40AF;border-radius:8px;padding:8px 14px;font-size:18px;font-weight:700;'>PT</div>")
          .append("<div>")
          .append("<h1>Complaint Report</h1>")
          .append("<div class='sub'>Political Transparency Portal — Group G143</div>")
          .append("</div></div></div>")
          .append("<div class='body'>")

          // Identification
          .append("<div class='section'>")
          .append("<div class='section-title'>Complaint Identification</div>")
          .append("<div class='grid'>")
          .append("<span class='label'>Submitted by:</span><span class='value'>").append(escapeHtml(citizen)).append("</span>")
          .append("<span class='label'>Category:</span><span class='value'>").append(escapeHtml(c.getCategory() != null ? c.getCategory().name() : "—")).append("</span>")
          .append("<span class='label'>Complaint date:</span><span class='value'>").append(c.getComplaintDate() != null ? c.getComplaintDate() : "—").append("</span>")
          .append("<span class='label'>Submitted at:</span><span class='value'>").append(c.getSubmittedAt() != null ? c.getSubmittedAt() : "—").append("</span>")
          .append("<span class='label'>Status:</span><span class='value'><span class='badge badge-").append(status.toLowerCase()).append("'>").append(escapeHtml(status)).append("</span></span>")
          .append("</div></div>");

        // Mandates
        sb.append("<div class='section'><div class='section-title'>Targeted Mandates</div>");
        for (Mandate m : c.getMandates()) {
            PoliticalAgent agent = consultCtrl.findAgentFor(m);
            String aname = agent != null ? agent.getName() : "?";
            String end = m.getEndDate() != null ? m.getEndDate().toString() : "ongoing";
            sb.append("<div class='mandate-item'><strong>").append(escapeHtml(aname)).append("</strong>  —  ")
              .append(escapeHtml(m.getPoliticalRole().toString())).append("  (").append(m.getStartDate()).append(" → ").append(end).append(")</div>");
        }
        sb.append("</div>");

        // Description
        sb.append("<div class='section'><div class='section-title'>Description</div>")
          .append("<div class='description'>").append(escapeHtml(c.getDescription())).append("</div>");
        if (c.getReferenceNote() != null)
            sb.append("<p style='font-size:12px;color:#64748b;margin-top:8px;'><strong>Reference note:</strong> ").append(escapeHtml(c.getReferenceNote())).append("</p>");
        if (c.getAttachment() != null) {
            String ext = c.getAttachment().contains(".") ? c.getAttachment().substring(c.getAttachment().lastIndexOf('.') + 1).toLowerCase() : "";
            if (List.of("jpg","jpeg","png","gif","bmp").contains(ext)) {
                File f = new File(c.getAttachment());
                if (f.exists()) {
                    sb.append("<div style='margin-top:12px;'><div class='section-title'>Attachment</div>")
                      .append("<img src='").append(f.toURI()).append("' style='max-width:100%;border-radius:8px;border:1px solid #e2e8f0;' alt='attachment'/></div>");
                }
            } else {
                sb.append("<p style='font-size:12px;color:#64748b;margin-top:8px;'><strong>Attachment:</strong> ").append(escapeHtml(new File(c.getAttachment()).getName())).append("</p>");
            }
        }
        sb.append("</div>");

        // Assessment result
        if (c.getStatus() == ComplaintStatus.CLOSED) {
            sb.append("<div class='section'><div class='assessed-box'>")
              .append("<div class='section-title'>Assessment Result</div>")
              .append("<div class='grid'>")
              .append("<span class='label'>Result:</span><span class='value' style='color:").append(c.getAssessmentResult() == ComplaintAssessmentResult.VALID ? "#15803d" : "#dc2626").append(";'>")
              .append(c.getAssessmentResult() != null ? c.getAssessmentResult().name() : "—").append("</span>");
            if (c.getAssessmentReason() != null)
                sb.append("<span class='label'>Reason:</span><span class='value'>").append(escapeHtml(c.getAssessmentReason())).append("</span>");
            sb.append("<span class='label'>Assessed by:</span><span class='value'>").append(c.getAssessedBy() != null ? escapeHtml(c.getAssessedBy().getName()) : "—").append("</span>")
              .append("<span class='label'>Assessed on:</span><span class='value'>").append(c.getAssessedAt() != null ? c.getAssessedAt() : "—").append("</span>")
              .append("</div></div></div>");
        }

        sb.append("</div>")
          .append("<div class='footer'>Generated on ").append(LocalDate.now())
          .append(" — Political Transparency Portal G143 — Use browser Print (Ctrl+P) to save as PDF.</div>")
          .append("</div></body></html>");
        return sb.toString();
    }

    private String escapeHtml(String s) {
        if (s == null) return "";
        return s.replace("&","&amp;").replace("<","&lt;").replace(">","&gt;").replace("\"","&quot;");
    }

    private void applyStatusColor(Label lbl, ComplaintStatus s) {
        if (s == null) return;
        lbl.setStyle(switch (s) {
            case OPEN         -> "-fx-text-fill:#D97706; -fx-font-weight:bold;";
            case UNDER_REVIEW -> "-fx-text-fill:#1E40AF; -fx-font-weight:bold;";
            case CLOSED       -> "-fx-text-fill:#15803d; -fx-font-weight:bold;";
        });
    }

    private void applyAssessColor(Label lbl, ComplaintAssessmentResult r) {
        if (r == null) return;
        lbl.setStyle(r == ComplaintAssessmentResult.VALID
                ? "-fx-text-fill:#15803d; -fx-font-weight:bold;"
                : "-fx-text-fill:#dc2626; -fx-font-weight:bold;");
    }

    private void showFeedback(String msg, boolean success) {
        ToastManager.show(tblComplaints, msg, success ? ToastManager.Type.SUCCESS : ToastManager.Type.ERROR);
    }

    private void hideFeedback() {}
}
