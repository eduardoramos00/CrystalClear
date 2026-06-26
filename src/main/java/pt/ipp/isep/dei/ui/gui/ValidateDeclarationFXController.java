package pt.ipp.isep.dei.ui.gui;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import pt.ipp.isep.dei.controller.ValidateDeclarationController;
import pt.ipp.isep.dei.domain.declaration.DeclarationOfInterests;
import pt.ipp.isep.dei.domain.declaration.item.*;
import pt.ipp.isep.dei.domain.declaration.section.*;
import pt.ipp.isep.dei.domain.user.EthicsCommitteeMember;
import pt.ipp.isep.dei.domain.user.User;
import pt.ipp.isep.dei.dto.DeclarationCommentDTO;
import pt.ipp.isep.dei.repository.Repositories;
import pt.ipp.isep.dei.service.email.EmailServiceFactory;

import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import java.util.ResourceBundle;

public class ValidateDeclarationFXController implements Initializable {

    @FXML private TableView<DeclarationOfInterests>          tblDeclarations;
    @FXML private TableColumn<DeclarationOfInterests, String> colAgent;
    @FXML private TableColumn<DeclarationOfInterests, String> colType;
    @FXML private TableColumn<DeclarationOfInterests, String> colYear;
    @FXML private TableColumn<DeclarationOfInterests, String> colDate;
    @FXML private Label lblCount;

    @FXML private VBox   emptyState;
    @FXML private ScrollPane detailScroll;

    @FXML private Label detAgent;
    @FXML private Label detType;
    @FXML private Label detYear;
    @FXML private Label detDate;
    @FXML private Label detPositions;
    @FXML private Label detIncomes;
    @FXML private Label detAssets;
    @FXML private Label detParts;
    @FXML private Label detFamily;

    @FXML private ListView<String> lvComments;
    @FXML private ComboBox<String> cbCommentTarget;
    @FXML private TextArea taComment;

    private ValidateDeclarationController ctrl;
    private DeclarationOfInterests selectedDeclaration;
    private final List<DeclarationCommentDTO> pendingComments = new ArrayList<>();
    private final List<Object> commentTargets = new ArrayList<>();

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        User user = SessionManager.getInstance().getCurrentUser();
        if (!(user instanceof EthicsCommitteeMember)) return;

        EthicsCommitteeMember member = (EthicsCommitteeMember) user;
        ctrl = new ValidateDeclarationController(
                Repositories.getInstance().getDeclarationOfInterestsRepository(), member,
                Repositories.getInstance().getNotificationRepository(),
                EmailServiceFactory.create());

        colAgent.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getSubmittedBy() != null ? c.getValue().getSubmittedBy().getName() : "—"));
        colType.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getDeclarationType() != null ? c.getValue().getDeclarationType().name() : "—"));
        colYear.setCellValueFactory(c -> new SimpleStringProperty(
                String.valueOf(c.getValue().getReferenceYear())));
        colDate.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getSubmissionDate() != null ? c.getValue().getSubmissionDate().toString() : "—"));

        tblDeclarations.getSelectionModel().selectedItemProperty().addListener(
                (obs, old, sel) -> onSelect(sel));

        loadData();
    }

    @FXML
    private void handleRefresh() {
        loadData();
        hideDetail();
    }

    @FXML
    private void handleAddComment() {
        if (selectedDeclaration == null) return;
        String targetStr = cbCommentTarget.getValue();
        String text = taComment.getText().trim();
        if (targetStr == null || targetStr.isEmpty()) {
            showFeedback("Select a comment target.", false);
            return;
        }
        if (text.isEmpty()) {
            showFeedback("Comment text cannot be empty.", false);
            return;
        }

        int idx = cbCommentTarget.getItems().indexOf(targetStr);
        if (idx < 0) return;
        Object target = commentTargets.get(idx);

        DeclarationCommentDTO dto;
        if (target instanceof Section) {
            dto = new DeclarationCommentDTO((Section) target, null, text);
        } else {
            dto = new DeclarationCommentDTO(null, (Item) target, text);
        }
        pendingComments.add(dto);
        lvComments.getItems().add("[" + targetStr + "] " + text);
        taComment.clear();
    }

    @FXML
    private void handleValidateCorrect() {
        if (ctrl == null || selectedDeclaration == null) return;
        try {
            ctrl.getDeclarationDetails(tblDeclarations.getSelectionModel().getSelectedIndex());
            ctrl.validateAsCorrect();
            showFeedback("Declaration validated as CORRECT.", true);
            loadData();
            hideDetail();
        } catch (Exception e) {
            showFeedback("Error: " + e.getMessage(), false);
        }
    }

    @FXML
    private void handleValidateIncorrect() {
        if (ctrl == null || selectedDeclaration == null) return;
        if (pendingComments.isEmpty()) {
            showFeedback("At least one comment is required to reject a declaration.", false);
            return;
        }
        try {
            ctrl.getDeclarationDetails(tblDeclarations.getSelectionModel().getSelectedIndex());
            ctrl.validateAsIncorrect(pendingComments);
            showFeedback("Declaration validated as INCORRECT (" + pendingComments.size() + " comment(s)).", true);
            loadData();
            hideDetail();
        } catch (Exception e) {
            showFeedback("Error: " + e.getMessage(), false);
        }
    }

    private void loadData() {
        if (ctrl == null) return;
        List<DeclarationOfInterests> list = ctrl.getSubmittedDeclarations();
        tblDeclarations.setItems(FXCollections.observableArrayList(list));
        lblCount.setText(list.size() + " pending");
    }

    private void onSelect(DeclarationOfInterests d) {
        if (d == null) { hideDetail(); return; }
        selectedDeclaration = d;
        pendingComments.clear();
        lvComments.getItems().clear();

        detAgent.setText(d.getSubmittedBy() != null ? d.getSubmittedBy().getName() : "—");
        detType.setText(d.getDeclarationType() != null ? d.getDeclarationType().name() : "—");
        detYear.setText(String.valueOf(d.getReferenceYear()));
        detDate.setText(d.getSubmissionDate() != null ? d.getSubmissionDate().toString() : "—");

        detPositions.setText(sectionDetail("Professional Positions", d.getProfessionalPositionSection()));
        detIncomes.setText(sectionDetail("Incomes", d.getIncomeSection()));
        detAssets.setText(sectionDetail("Assets", d.getAssetSection()));
        detParts.setText(sectionDetail("Business Participations", d.getBusinessParticipationSection()));
        detFamily.setText(sectionDetail("Family Members", d.getHouseholdSection()));

        buildCommentTargets(d);

        emptyState.setManaged(false);
        emptyState.setVisible(false);
        detailScroll.setManaged(true);
        detailScroll.setVisible(true);

        hideFeedback();
    }

    private void buildCommentTargets(DeclarationOfInterests d) {
        commentTargets.clear();
        List<String> labels = new ArrayList<>();

        addSectionTargets(d.getProfessionalPositionSection(), "Positions", labels);
        addSectionTargets(d.getIncomeSection(), "Income", labels);
        addSectionTargets(d.getAssetSection(), "Assets", labels);
        addSectionTargets(d.getBusinessParticipationSection(), "Participations", labels);
        addSectionTargets(d.getHouseholdSection(), "Household", labels);

        cbCommentTarget.setItems(FXCollections.observableArrayList(labels));
    }

    private void addSectionTargets(Section section, String name, List<String> labels) {
        if (section == null) return;
        labels.add("[Section] " + name);
        commentTargets.add(section);
        List<Item> items = getSectionItems(section);
        for (int i = 0; i < items.size(); i++) {
            labels.add("[" + name + " item " + (i + 1) + "] " + items.get(i).toString());
            commentTargets.add(items.get(i));
        }
    }

    private List<Item> getSectionItems(Section section) {
        List<Item> items = new ArrayList<>();
        if (section instanceof ProfessionalPositionSection)
            items.addAll(((ProfessionalPositionSection) section).getItems());
        else if (section instanceof IncomeSection)
            items.addAll(((IncomeSection) section).getItems());
        else if (section instanceof AssetSection)
            items.addAll(((AssetSection) section).getItems());
        else if (section instanceof BusinessParticipationSection)
            items.addAll(((BusinessParticipationSection) section).getItems());
        else if (section instanceof HouseholdSection)
            items.addAll(((HouseholdSection) section).getItems());
        return items;
    }

    private String sectionDetail(String name, Section section) {
        List<Item> items = section == null ? new ArrayList<>() : getSectionItems(section);
        StringBuilder sb = new StringBuilder(name + " (" + items.size() + ")");
        if (items.isEmpty()) {
            sb.append(": none");
        } else {
            for (Item item : items) sb.append("\n    • ").append(item);
        }
        return sb.toString();
    }

    private void hideDetail() {
        selectedDeclaration = null;
        emptyState.setManaged(true);
        emptyState.setVisible(true);
        detailScroll.setManaged(false);
        detailScroll.setVisible(false);
        hideFeedback();
    }

    private void showFeedback(String msg, boolean success) {
        ToastManager.show(tblDeclarations, msg, success ? ToastManager.Type.SUCCESS : ToastManager.Type.ERROR);
    }

    private void hideFeedback() {}
}
