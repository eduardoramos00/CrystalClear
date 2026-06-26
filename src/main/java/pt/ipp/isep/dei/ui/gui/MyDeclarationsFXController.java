package pt.ipp.isep.dei.ui.gui;

import javafx.beans.property.SimpleStringProperty;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import pt.ipp.isep.dei.controller.ConsultDeclarationController;
import pt.ipp.isep.dei.domain.declaration.DeclarationComment;
import pt.ipp.isep.dei.domain.declaration.DeclarationOfInterests;
import pt.ipp.isep.dei.domain.enums.DeclarationStatus;
import pt.ipp.isep.dei.domain.user.PoliticalAgent;
import pt.ipp.isep.dei.domain.user.User;
import pt.ipp.isep.dei.dto.DeclarationSummaryDTO;
import pt.ipp.isep.dei.repository.Repositories;

import java.net.URL;
import java.util.List;
import java.util.ResourceBundle;

/**
 * JavaFX controller for the "My Declarations" screen (US07).
 * Displays the list of submitted declarations for the current Political Agent
 * and shows a detail panel when one is selected.
 */
public class MyDeclarationsFXController implements Initializable {

    @FXML private TableView<DeclarationOfInterests>          tblDeclarations;
    @FXML private TableColumn<DeclarationOfInterests, String> colType;
    @FXML private TableColumn<DeclarationOfInterests, String> colYear;
    @FXML private TableColumn<DeclarationOfInterests, String> colDate;
    @FXML private TableColumn<DeclarationOfInterests, String> colStatus;
    @FXML private Label lblCount;

    // Detail panel
    @FXML private VBox   detailPanel;
    @FXML private Label  detType;
    @FXML private Label  detYear;
    @FXML private Label  detDate;
    @FXML private Label  detStatus;
    @FXML private VBox   sectionsBox;
    @FXML private Label  lblNoAgent;
    @FXML private VBox   commentsSection;
    @FXML private ListView<String> lvComments;

    private ConsultDeclarationController ctrl;

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        User user = SessionManager.getInstance().getCurrentUser();
        if (!(user instanceof PoliticalAgent)) {
            if (lblNoAgent != null) { lblNoAgent.setVisible(true); lblNoAgent.setManaged(true); }
            return;
        }
        PoliticalAgent agent = (PoliticalAgent) user;
        ctrl = new ConsultDeclarationController(
                Repositories.getInstance().getDeclarationOfInterestsRepository(), agent);

        colType.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getDeclarationType() != null
                        ? c.getValue().getDeclarationType().name() : "—"));
        colYear.setCellValueFactory(c -> new SimpleStringProperty(
                String.valueOf(c.getValue().getReferenceYear())));
        colDate.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getSubmissionDate() != null
                        ? c.getValue().getSubmissionDate().toString() : "—"));
        colStatus.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getStatus() != null
                        ? c.getValue().getStatus().name() : "—"));

        tblDeclarations.getSelectionModel().selectedItemProperty().addListener(
                (obs, old, sel) -> { if (sel != null) showDetail(sel); else hideDetail(); });

        loadData();
    }

    @FXML
    private void handleRefresh() {
        loadData();
        hideDetail();
    }

    private void loadData() {
        tblDeclarations.getItems().clear();
        if (ctrl == null) return;
        List<DeclarationOfInterests> list = ctrl.listSubmittedDeclarations();
        tblDeclarations.getItems().addAll(list);
        lblCount.setText(list.size() + " declaration(s)");
    }

    private void showDetail(DeclarationOfInterests decl) {
        DeclarationSummaryDTO dto = ctrl.getDeclarationDetail(decl);
        detType.setText(dto.getDeclarationType()   != null ? dto.getDeclarationType().name()  : "—");
        detYear.setText(String.valueOf(dto.getReferenceYear()));
        detDate.setText(dto.getSubmissionDate()    != null ? dto.getSubmissionDate().toString() : "—");
        detStatus.setText(dto.getStatus()          != null ? dto.getStatus().name()             : "—");
        buildSections(dto);

        // Show rejection comments when status is REJECTED
        List<DeclarationComment> comments = decl.getComments();
        if (decl.getStatus() == DeclarationStatus.REJECTED && !comments.isEmpty()) {
            lvComments.getItems().clear();
            for (DeclarationComment c : comments) {
                String target = c.getTargetSection() != null
                        ? "[Section] " + c.getTargetSection().getClass().getSimpleName()
                        : "[Item] " + (c.getTargetItem() != null ? c.getTargetItem().toString() : "?");
                String author = c.getAuthor() != null ? c.getAuthor().getName() : "Committee";
                lvComments.getItems().add(author + " → " + target + ": " + c.getText());
            }
            commentsSection.setManaged(true);
            commentsSection.setVisible(true);
        } else {
            commentsSection.setManaged(false);
            commentsSection.setVisible(false);
        }

        detailPanel.setVisible(true);
        detailPanel.setManaged(true);
    }

    private void hideDetail() {
        detailPanel.setVisible(false);
        detailPanel.setManaged(false);
    }

    private void buildSections(DeclarationSummaryDTO dto) {
        sectionsBox.getChildren().clear();
        sectionsBox.getChildren().addAll(
            sectionCard("Professional Positions", dto.getPositions(), "#1E40AF", "#EFF6FF"),
            sectionCard("Incomes", dto.getIncomes(), "#15803d", "#F0FDF4"),
            sectionCard("Assets", dto.getAssets(), "#92400e", "#FFFBEB"),
            sectionCard("Business Participations", dto.getParticipations(), "#6B21A8", "#FAF5FF"),
            sectionCard("Household Members", dto.getFamilyMembers(), "#0F766E", "#F0FDFA")
        );
    }

    private VBox sectionCard(String title, List<?> items, String accent, String bg) {
        VBox card = new VBox(6);
        card.setStyle(
            "-fx-background-color: " + bg + ";" +
            "-fx-background-radius: 8;" +
            "-fx-border-color: " + accent + ";" +
            "-fx-border-radius: 8;" +
            "-fx-border-width: 0 0 0 3;" +
            "-fx-padding: 10 12 10 14;");

        HBox header = new HBox(8);
        header.setAlignment(Pos.CENTER_LEFT);

        Label titleLabel = new Label(title);
        titleLabel.setStyle("-fx-font-size: 12px; -fx-font-weight: bold; -fx-text-fill: " + accent + ";");

        int count = items == null ? 0 : items.size();
        Label badge = new Label(String.valueOf(count));
        badge.setStyle(
            "-fx-background-color: " + accent + ";" +
            "-fx-text-fill: white;" +
            "-fx-font-size: 10px;" +
            "-fx-font-weight: bold;" +
            "-fx-background-radius: 10;" +
            "-fx-padding: 1 7 1 7;");

        HBox spacer = new HBox();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        header.getChildren().addAll(titleLabel, spacer, badge);
        card.getChildren().add(header);

        if (count == 0) {
            Label none = new Label("none");
            none.setStyle("-fx-text-fill: #94a3b8; -fx-font-size: 11px; -fx-font-style: italic;");
            card.getChildren().add(none);
        } else {
            for (Object item : items) {
                Label row = new Label("• " + item.toString());
                row.setWrapText(true);
                row.setStyle("-fx-font-size: 11px; -fx-text-fill: #334155;");
                card.getChildren().add(row);
            }
        }
        return card;
    }
}