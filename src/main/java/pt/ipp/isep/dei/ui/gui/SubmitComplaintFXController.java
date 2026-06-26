package pt.ipp.isep.dei.ui.gui;

import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.input.DragEvent;
import javafx.scene.input.Dragboard;
import javafx.scene.input.TransferMode;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;
import pt.ipp.isep.dei.controller.SubmitComplaintController;
import pt.ipp.isep.dei.domain.complaint.Complaint;
import pt.ipp.isep.dei.domain.enums.ComplaintCategory;
import pt.ipp.isep.dei.domain.mandate.Mandate;
import pt.ipp.isep.dei.domain.user.Citizen;
import pt.ipp.isep.dei.domain.user.PoliticalAgent;
import pt.ipp.isep.dei.domain.user.User;
import pt.ipp.isep.dei.dto.ComplaintDTO;
import pt.ipp.isep.dei.repository.Repositories;
import pt.ipp.isep.dei.service.ComplaintSubmissionService;

import java.io.File;
import java.net.URL;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.ResourceBundle;

public class SubmitComplaintFXController implements Initializable {

    @FXML private ComboBox<PoliticalAgent> cbAgent;
    @FXML private ComboBox<Mandate>        cbMandate;
    @FXML private DatePicker               dpComplaintDate;
    @FXML private ComboBox<ComplaintCategory> cbCategory;
    @FXML private TextArea                 taDescription;
    @FXML private TextField                tfRefNote;

    @FXML private VBox  dropZone;
    @FXML private HBox  attachmentBar;
    @FXML private Label lblAttachIcon;
    @FXML private Label lblAttachName;

    private SubmitComplaintController ctrl;
    private String attachmentPath;

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        User user = SessionManager.getInstance().getCurrentUser();
        if (!(user instanceof Citizen)) {
            showFeedback("Access restricted to Citizens.", false);
            return;
        }
        Citizen citizen = (Citizen) user;
        ctrl = new SubmitComplaintController(
                Repositories.getInstance().getComplaintRepository(),
                Repositories.getInstance().getUserRepository(),
                new ComplaintSubmissionService(),
                citizen);

        List<PoliticalAgent> agents = ctrl.getPoliticalAgents();
        cbAgent.setItems(FXCollections.observableArrayList(agents));
        cbAgent.setConverter(agentConverter());

        cbCategory.setItems(FXCollections.observableArrayList(ComplaintCategory.values()));
        cbCategory.getSelectionModel().selectFirst();

        dpComplaintDate.setValue(LocalDate.now());

        setupDragDrop();
    }

    @FXML
    private void handleAgentSelected() {
        PoliticalAgent agent = cbAgent.getValue();
        if (agent == null) { cbMandate.setItems(FXCollections.emptyObservableList()); return; }
        List<Mandate> mandates = ctrl.getMandatesForAgent(agent);
        cbMandate.setItems(FXCollections.observableArrayList(mandates));
        cbMandate.setConverter(new javafx.util.StringConverter<Mandate>() {
            @Override public String toString(Mandate m) {
                if (m == null) return "";
                String end = m.getEndDate() != null ? m.getEndDate().toString() : "ongoing";
                return m.getPoliticalRole() + "  (" + m.getStartDate() + " → " + end + ")";
            }
            @Override public Mandate fromString(String s) { return null; }
        });
        if (!mandates.isEmpty()) cbMandate.getSelectionModel().selectFirst();
    }

    @FXML
    private void handleBrowseAttachment() {
        FileChooser chooser = new FileChooser();
        chooser.setTitle("Choose Attachment");
        chooser.getExtensionFilters().addAll(
                new FileChooser.ExtensionFilter("All Supported", "*.jpg","*.jpeg","*.png","*.gif","*.pdf","*.doc","*.docx","*.txt"),
                new FileChooser.ExtensionFilter("Images", "*.jpg","*.jpeg","*.png","*.gif"),
                new FileChooser.ExtensionFilter("Documents", "*.pdf","*.doc","*.docx","*.txt"),
                new FileChooser.ExtensionFilter("All Files", "*.*")
        );
        File file = chooser.showOpenDialog(dropZone.getScene().getWindow());
        if (file != null) setAttachment(file);
    }

    @FXML
    private void handleRemoveAttachment() {
        attachmentPath = null;
        attachmentBar.setManaged(false);
        attachmentBar.setVisible(false);
        dropZone.setStyle(dropZone.getStyle().replace("-fx-background-color: #f0fdf4;", "-fx-background-color: #f0f9ff;")
                .replace("-fx-border-color: #86efac;", "-fx-border-color: #93c5fd;"));
    }

    @FXML
    private void handleSubmit() {
        if (ctrl == null) { showFeedback("Access restricted to Citizens.", false); return; }
        hideFeedback();

        PoliticalAgent agent = cbAgent.getValue();
        Mandate mandate = cbMandate.getValue();
        LocalDate date = dpComplaintDate.getValue();
        ComplaintCategory category = cbCategory.getValue();
        String desc = taDescription.getText().trim();
        String refNote = tfRefNote.getText().trim();

        if (agent == null)    { showFeedback("Please select a political agent.", false); return; }
        if (mandate == null)  { showFeedback("Please select a mandate.", false); return; }
        if (date == null)     { showFeedback("Please select a complaint date.", false); return; }

        // Validate the DatePicker editor text — getValue() may return a stale valid
        // date even when the user typed something unparseable in the text field.
        try {
            String editorText = dpComplaintDate.getEditor().getText();
            LocalDate parsed = dpComplaintDate.getConverter().fromString(editorText);
            if (parsed == null || !parsed.equals(date)) {
                showFeedback("Invalid complaint date. Please select a valid date from the calendar.", false);
                return;
            }
        } catch (Exception ex) {
            showFeedback("Invalid complaint date. Please select a valid date from the calendar.", false);
            return;
        }

        if (category == null) { showFeedback("Please select a category.", false); return; }
        if (desc.isEmpty())   { showFeedback("Description is mandatory.", false); return; }

        List<Mandate> mandates = new ArrayList<>();
        mandates.add(mandate);

        try {
            ComplaintDTO dto = new ComplaintDTO(
                    desc, date, category, mandates,
                    refNote.isEmpty() ? null : refNote,
                    attachmentPath);
            Complaint complaint = ctrl.submitComplaint(dto);
            showFeedback("Complaint submitted successfully. Status: " + complaint.getStatus(), true);
            clearForm();
        } catch (Exception e) {
            showFeedback("Error: " + e.getMessage(), false);
        }
    }

    @FXML
    private void handleClear() {
        clearForm();
        hideFeedback();
    }

    private void clearForm() {
        cbAgent.getSelectionModel().clearSelection();
        cbMandate.setItems(FXCollections.emptyObservableList());
        dpComplaintDate.setValue(LocalDate.now());
        cbCategory.getSelectionModel().selectFirst();
        taDescription.clear();
        tfRefNote.clear();
        attachmentPath = null;
        attachmentBar.setManaged(false);
        attachmentBar.setVisible(false);
    }

    private void setupDragDrop() {
        dropZone.setOnDragOver(event -> {
            Dragboard db = event.getDragboard();
            if (db.hasFiles()) {
                event.acceptTransferModes(TransferMode.COPY);
                dropZone.setStyle(buildDropZoneStyle(true));
            }
            event.consume();
        });

        dropZone.setOnDragExited(event -> {
            if (attachmentPath == null) dropZone.setStyle(buildDropZoneStyle(false));
            event.consume();
        });

        dropZone.setOnDragDropped(event -> {
            Dragboard db = event.getDragboard();
            boolean success = false;
            if (db.hasFiles() && !db.getFiles().isEmpty()) {
                setAttachment(db.getFiles().get(0));
                success = true;
            }
            event.setDropCompleted(success);
            event.consume();
        });
    }

    private void setAttachment(File file) {
        attachmentPath = file.getAbsolutePath();
        String name = file.getName();
        lblAttachName.setText(name);

        String ext = name.contains(".") ? name.substring(name.lastIndexOf('.') + 1).toLowerCase() : "";
        lblAttachIcon.setText(switch (ext) {
            case "jpg", "jpeg", "png", "gif" -> "🖼";
            case "pdf" -> "📄";
            case "doc", "docx" -> "📝";
            default -> "📎";
        });

        attachmentBar.setManaged(true);
        attachmentBar.setVisible(true);
        dropZone.setStyle(buildDropZoneStyle(false).replace("#f0f9ff", "#f0fdf4").replace("#93c5fd", "#86efac").replace("#1E40AF", "#15803d"));
    }

    private String buildDropZoneStyle(boolean highlighted) {
        String bg = highlighted ? "#e0f2fe" : "#f0f9ff";
        String border = highlighted ? "#60a5fa" : "#93c5fd";
        return "-fx-background-color: " + bg + "; -fx-background-radius: 10; -fx-border-color: " + border +
                "; -fx-border-radius: 10; -fx-border-width: 2; -fx-border-style: dashed; -fx-padding: 28 20 28 20; -fx-cursor: hand;";
    }

    private javafx.util.StringConverter<PoliticalAgent> agentConverter() {
        return new javafx.util.StringConverter<PoliticalAgent>() {
            @Override public String toString(PoliticalAgent a) { return a == null ? "" : a.getName(); }
            @Override public PoliticalAgent fromString(String s) { return null; }
        };
    }

    private void showFeedback(String msg, boolean success) {
        ToastManager.show(cbAgent, msg, success ? ToastManager.Type.SUCCESS : ToastManager.Type.ERROR);
    }

    private void hideFeedback() {}
}
