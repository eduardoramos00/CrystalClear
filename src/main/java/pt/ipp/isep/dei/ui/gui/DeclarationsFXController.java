package pt.ipp.isep.dei.ui.gui;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import pt.ipp.isep.dei.domain.declaration.DeclarationComment;
import pt.ipp.isep.dei.domain.declaration.DeclarationOfInterests;
import pt.ipp.isep.dei.domain.declaration.item.*;
import pt.ipp.isep.dei.domain.declaration.section.*;
import pt.ipp.isep.dei.domain.enums.DeclarationStatus;
import pt.ipp.isep.dei.repository.Repositories;

import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import java.util.ResourceBundle;
import java.util.stream.Collectors;

public class DeclarationsFXController implements Initializable {

    @FXML private TableView<DeclarationOfInterests>          tblDeclarations;
    @FXML private TableColumn<DeclarationOfInterests, String> colAgent;
    @FXML private TableColumn<DeclarationOfInterests, String> colType;
    @FXML private TableColumn<DeclarationOfInterests, String> colYear;
    @FXML private TableColumn<DeclarationOfInterests, String> colStatus;
    @FXML private TableColumn<DeclarationOfInterests, String> colDate;
    @FXML private Label lblTotal;
    @FXML private ComboBox<String> cbStatusFilter;

    @FXML private VBox       emptyState;
    @FXML private ScrollPane detailPane;

    @FXML private Label detAgent;
    @FXML private Label detType;
    @FXML private Label detYear;
    @FXML private Label detStatus;
    @FXML private Label detDate;
    @FXML private Label detValidator;
    @FXML private Label detPositions;
    @FXML private Label detIncomes;
    @FXML private Label detAssets;
    @FXML private Label detParts;
    @FXML private Label detFamily;

    @FXML private VBox       commentsSection;
    @FXML private ListView<String> lvComments;

    private List<DeclarationOfInterests> allDeclarations = new ArrayList<>();

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        colAgent.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getSubmittedBy() != null ? c.getValue().getSubmittedBy().getName() : "—"));
        colType.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getDeclarationType() != null ? c.getValue().getDeclarationType().name() : "—"));
        colYear.setCellValueFactory(c -> new SimpleStringProperty(
                String.valueOf(c.getValue().getReferenceYear())));
        colStatus.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getStatus() != null ? c.getValue().getStatus().name() : "—"));
        colDate.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getSubmissionDate() != null ? c.getValue().getSubmissionDate().toString() : "—"));

        List<String> filters = new ArrayList<>();
        filters.add("ALL");
        for (DeclarationStatus s : DeclarationStatus.values()) filters.add(s.name());
        cbStatusFilter.setItems(FXCollections.observableArrayList(filters));
        cbStatusFilter.getSelectionModel().selectFirst();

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
    private void handleFilter() {
        applyFilter();
    }

    private void loadData() {
        allDeclarations = new ArrayList<>(
                Repositories.getInstance().getDeclarationOfInterestsRepository().findAll());
        applyFilter();
    }

    private void applyFilter() {
        String filter = cbStatusFilter.getValue();
        List<DeclarationOfInterests> shown;
        if (filter == null || filter.equals("ALL")) {
            shown = allDeclarations;
        } else {
            DeclarationStatus status = DeclarationStatus.valueOf(filter);
            shown = allDeclarations.stream()
                    .filter(d -> d.getStatus() == status)
                    .collect(Collectors.toList());
        }
        tblDeclarations.setItems(FXCollections.observableArrayList(shown));
        lblTotal.setText(shown.size() + " declaration(s)");
    }

    private void onSelect(DeclarationOfInterests d) {
        if (d == null) { hideDetail(); return; }

        detAgent.setText(d.getSubmittedBy() != null ? d.getSubmittedBy().getName() : "—");
        detType.setText(d.getDeclarationType() != null ? d.getDeclarationType().name() : "—");
        detYear.setText(String.valueOf(d.getReferenceYear()));
        detStatus.setText(d.getStatus() != null ? d.getStatus().name() : "—");
        detDate.setText(d.getSubmissionDate() != null ? d.getSubmissionDate().toString() : "—");
        detValidator.setText(d.getValidatedBy() != null ? d.getValidatedBy().getName() : "—");

        detPositions.setText(sectionDetail("Professional Positions", d.getProfessionalPositionSection()));
        detIncomes.setText(sectionDetail("Incomes", d.getIncomeSection()));
        detAssets.setText(sectionDetail("Assets", d.getAssetSection()));
        detParts.setText(sectionDetail("Business Participations", d.getBusinessParticipationSection()));
        detFamily.setText(sectionDetail("Family Members", d.getHouseholdSection()));

        List<DeclarationComment> comments = d.getComments();
        if (!comments.isEmpty()) {
            lvComments.getItems().clear();
            for (DeclarationComment c : comments) {
                String author = c.getAuthor() != null ? c.getAuthor().getName() : "?";
                String target = c.getTargetSection() != null
                        ? "[Section] " + c.getTargetSection().getClass().getSimpleName()
                        : "[Item] " + (c.getTargetItem() != null ? c.getTargetItem().toString() : "?");
                lvComments.getItems().add(author + " → " + target + ": " + c.getText());
            }
            commentsSection.setManaged(true);
            commentsSection.setVisible(true);
        } else {
            commentsSection.setManaged(false);
            commentsSection.setVisible(false);
        }

        emptyState.setManaged(false);
        emptyState.setVisible(false);
        detailPane.setManaged(true);
        detailPane.setVisible(true);
    }

    private void hideDetail() {
        emptyState.setManaged(true);
        emptyState.setVisible(true);
        detailPane.setManaged(false);
        detailPane.setVisible(false);
    }

    private String sectionDetail(String name, Section section) {
        List<Item> items = getSectionItems(section);
        StringBuilder sb = new StringBuilder(name + " (" + items.size() + ")");
        if (items.isEmpty()) {
            sb.append(": none");
        } else {
            for (Item item : items) sb.append("\n    • ").append(item);
        }
        return sb.toString();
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
}
