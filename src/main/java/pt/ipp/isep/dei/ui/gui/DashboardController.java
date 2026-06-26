package pt.ipp.isep.dei.ui.gui;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;
import pt.ipp.isep.dei.domain.complaint.Complaint;
import pt.ipp.isep.dei.domain.declaration.DeclarationOfInterests;
import pt.ipp.isep.dei.domain.enums.ComplaintStatus;
import pt.ipp.isep.dei.domain.enums.DeclarationStatus;
import pt.ipp.isep.dei.domain.user.Administrator;
import pt.ipp.isep.dei.domain.user.Citizen;
import pt.ipp.isep.dei.domain.user.EthicsCommitteeMember;
import pt.ipp.isep.dei.domain.user.Journalist;
import pt.ipp.isep.dei.domain.user.PoliticalAgent;
import pt.ipp.isep.dei.domain.user.User;
import pt.ipp.isep.dei.repository.Repositories;

import java.net.URL;
import java.util.List;
import java.util.ResourceBundle;

/**
 * Role-aware dashboard: each user type sees only the metrics and listings
 * that are relevant to it (e.g. a Political Agent sees his own declarations,
 * the Ethics Committee sees the validation queue, the Administrator sees
 * platform-wide management numbers).
 */
public class DashboardController implements Initializable {

    @FXML private Label lblWelcome;

    @FXML private Label lblKpiTitle1; @FXML private Label lblKpiValue1; @FXML private Label lblKpiHint1;
    @FXML private Label lblKpiTitle2; @FXML private Label lblKpiValue2; @FXML private Label lblKpiHint2;
    @FXML private Label lblKpiTitle3; @FXML private Label lblKpiValue3; @FXML private Label lblKpiHint3;
    @FXML private Label lblKpiTitle4; @FXML private Label lblKpiValue4; @FXML private Label lblKpiHint4;
    @FXML private Label lblKpiTitle5; @FXML private Label lblKpiValue5; @FXML private Label lblKpiHint5;
    @FXML private Label lblKpiTitle6; @FXML private Label lblKpiValue6; @FXML private Label lblKpiHint6;

    @FXML private GridPane row2;
    @FXML private VBox card5;
    @FXML private VBox card6;
    @FXML private VBox statusCard;

    @FXML private VBox declCard;
    @FXML private Label lblTableTitle;
    @FXML private TableView<DeclarationOfInterests>           recentTable;
    @FXML private TableColumn<DeclarationOfInterests, String> colRecentAgent;
    @FXML private TableColumn<DeclarationOfInterests, String> colRecentYear;
    @FXML private TableColumn<DeclarationOfInterests, String> colRecentType;
    @FXML private TableColumn<DeclarationOfInterests, String> colRecentStatus;
    @FXML private TableColumn<DeclarationOfInterests, String> colRecentDate;

    @FXML private VBox complaintsCard;
    @FXML private TableView<Complaint>           complaintsTable;
    @FXML private TableColumn<Complaint, String> colCompCategory;
    @FXML private TableColumn<Complaint, String> colCompDate;
    @FXML private TableColumn<Complaint, String> colCompStatus;
    @FXML private TableColumn<Complaint, String> colCompResult;

    private static final String BLUE  = "metric-value-blue";
    private static final String AMBER = "metric-value-amber";
    private static final String GREEN = "metric-value-green";
    private static final String RED   = "metric-value-red";
    private static final String SLATE = "metric-value-slate";

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        setupDeclarationColumns();
        setupComplaintColumns();
        refreshMetrics();
    }

    @FXML
    private void handleRefresh() {
        refreshMetrics();
    }

    private void refreshMetrics() {
        User user = SessionManager.getInstance().getCurrentUser();

        if (user instanceof PoliticalAgent) {
            showAgentDashboard((PoliticalAgent) user);
        } else if (user instanceof EthicsCommitteeMember) {
            showEthicsDashboard(user);
        } else if (user instanceof Citizen) {
            showCitizenDashboard((Citizen) user);
        } else if (user instanceof Journalist) {
            showJournalistDashboard(user);
        } else {
            showAdminDashboard(user);
        }
    }

    // --- Administrator (also the fallback when no user is in session) ---

    private void showAdminDashboard(User user) {
        Repositories repos = Repositories.getInstance();
        List<DeclarationOfInterests> all = repos.getDeclarationOfInterestsRepository().findAll();

        welcome(user, "Platform management overview");

        setKpi(1, "PENDING REQUESTS", repos.getRegistrationRequestRepository().findPending().size(),
                "registration requests to review", AMBER);
        setKpi(2, "POLITICAL AGENTS", repos.getPoliticalAgentRepository().findAll().size(),
                "registered in the portal", BLUE);
        setKpi(3, "INSTITUTIONS", repos.getInstitutionRepository().findAll().size(),
                "registered in the system", SLATE);
        setKpi(4, "TOTAL USERS", repos.getUserRepository().findAll().size(),
                "with platform access", GREEN);
        setKpi(5, "TOTAL DECLARATIONS", all.size(),
                "registered in the system", BLUE);
        setKpi(6, "OPEN COMPLAINTS", countComplaints(ComplaintStatus.OPEN),
                "awaiting ethics committee", AMBER);

        setVisible(statusCard, true);
        setVisible(card5, true);
        setVisible(card6, true);
        setVisible(row2, true);

        lblTableTitle.setText("Recent Declarations");
        colRecentAgent.setVisible(true);
        recentTable.setItems(FXCollections.observableArrayList(all));
        setVisible(declCard, true);
        setVisible(complaintsCard, false);
    }

    // --- Ethics Committee Member ---

    private void showEthicsDashboard(User user) {
        Repositories repos = Repositories.getInstance();
        List<DeclarationOfInterests> all = repos.getDeclarationOfInterestsRepository().findAll();
        List<DeclarationOfInterests> submitted =
                repos.getDeclarationOfInterestsRepository().findByStatus(DeclarationStatus.SUBMITTED);

        welcome(user, "Validation and oversight overview");

        setKpi(1, "PENDING VALIDATION", submitted.size(), "awaiting your decision", AMBER);
        setKpi(2, "VALIDATED", countDeclarations(all, DeclarationStatus.VALIDATED),
                "approved by the committee", GREEN);
        setKpi(3, "REJECTED", countDeclarations(all, DeclarationStatus.REJECTED),
                "with inconsistencies", RED);
        setKpi(4, "OPEN COMPLAINTS", countComplaints(ComplaintStatus.OPEN),
                "awaiting assessment", BLUE);
        setKpi(5, "TOTAL DECLARATIONS", all.size(), "registered in the system", SLATE);
        setKpi(6, "POLITICAL AGENTS", repos.getPoliticalAgentRepository().findAll().size(),
                "registered in the portal", BLUE);

        setVisible(statusCard, false);
        setVisible(card5, true);
        setVisible(card6, true);
        setVisible(row2, true);

        lblTableTitle.setText("Declarations Awaiting Validation");
        colRecentAgent.setVisible(true);
        recentTable.setItems(FXCollections.observableArrayList(submitted));
        setVisible(declCard, true);
        setVisible(complaintsCard, false);
    }

    // --- Political Agent ---

    private void showAgentDashboard(PoliticalAgent agent) {
        Repositories repos = Repositories.getInstance();
        List<DeclarationOfInterests> mine =
                repos.getDeclarationOfInterestsRepository().findByAgent(agent);

        welcome(agent, "Your declarations at a glance");

        setKpi(1, "MY DECLARATIONS", mine.size(), "submitted by you", BLUE);
        setKpi(2, "VALIDATED", countDeclarations(mine, DeclarationStatus.VALIDATED),
                "approved by the committee", GREEN);
        setKpi(3, "PENDING VALIDATION", countDeclarations(mine, DeclarationStatus.SUBMITTED),
                "awaiting ethics committee", AMBER);
        setKpi(4, "REJECTED", countDeclarations(mine, DeclarationStatus.REJECTED),
                "need your attention", RED);
        setKpi(5, "UNREAD NOTIFICATIONS",
                repos.getNotificationRepository().countUnreadByUser(agent),
                "in your inbox", AMBER);

        setVisible(statusCard, false);
        setVisible(card5, true);
        setVisible(card6, false);
        setVisible(row2, true);

        lblTableTitle.setText("My Declarations");
        colRecentAgent.setVisible(false);
        recentTable.setItems(FXCollections.observableArrayList(mine));
        setVisible(declCard, true);
        setVisible(complaintsCard, false);
    }

    // --- Journalist ---

    private void showJournalistDashboard(User user) {
        Repositories repos = Repositories.getInstance();
        List<DeclarationOfInterests> validated =
                repos.getDeclarationOfInterestsRepository().findByStatus(DeclarationStatus.VALIDATED);

        welcome(user, "Public transparency data overview");

        setKpi(1, "PUBLIC DECLARATIONS", validated.size(), "validated and consultable", GREEN);
        setKpi(2, "POLITICAL AGENTS", repos.getPoliticalAgentRepository().findAll().size(),
                "registered in the portal", BLUE);
        setKpi(3, "TOTAL DECLARATIONS", repos.getDeclarationOfInterestsRepository().findAll().size(),
                "registered in the system", SLATE);
        setKpi(4, "INSTITUTIONS", repos.getInstitutionRepository().findAll().size(),
                "registered in the system", BLUE);

        setVisible(statusCard, false);
        setVisible(card5, false);
        setVisible(card6, false);
        setVisible(row2, false);

        lblTableTitle.setText("Validated (Public) Declarations");
        colRecentAgent.setVisible(true);
        recentTable.setItems(FXCollections.observableArrayList(validated));
        setVisible(declCard, true);
        setVisible(complaintsCard, false);
    }

    // --- Citizen ---

    private void showCitizenDashboard(Citizen citizen) {
        Repositories repos = Repositories.getInstance();
        List<Complaint> mine = repos.getComplaintRepository().findBySubmittedBy(citizen);

        welcome(citizen, "Your complaints and notifications");

        setKpi(1, "MY COMPLAINTS", mine.size(), "submitted by you", BLUE);
        setKpi(2, "OPEN", countComplaints(mine, ComplaintStatus.OPEN),
                "awaiting ethics committee", AMBER);
        setKpi(3, "UNDER REVIEW", countComplaints(mine, ComplaintStatus.UNDER_REVIEW),
                "being investigated", SLATE);
        setKpi(4, "CLOSED", countComplaints(mine, ComplaintStatus.CLOSED),
                "assessment concluded", GREEN);
        setKpi(5, "UNREAD NOTIFICATIONS",
                repos.getNotificationRepository().countUnreadByUser(citizen),
                "in your inbox", AMBER);

        setVisible(statusCard, false);
        setVisible(card5, true);
        setVisible(card6, false);
        setVisible(row2, true);

        complaintsTable.setItems(FXCollections.observableArrayList(mine));
        setVisible(complaintsCard, true);
        setVisible(declCard, false);
    }

    // --- Helpers ---

    private void welcome(User user, String overview) {
        String name = user != null ? user.getName() : null;
        lblWelcome.setText(name != null ? "Welcome, " + name + " — " + overview : overview);
    }

    private void setKpi(int slot, String title, long value, String hint, String colorClass) {
        Label lblTitle = kpiLabel(slot, 'T');
        Label lblValue = kpiLabel(slot, 'V');
        Label lblHint  = kpiLabel(slot, 'H');
        lblTitle.setText(title);
        lblValue.setText(String.valueOf(value));
        lblHint.setText(hint);
        lblValue.getStyleClass().removeAll(BLUE, AMBER, GREEN, RED, SLATE);
        lblValue.getStyleClass().add(colorClass);
    }

    private Label kpiLabel(int slot, char part) {
        switch (slot) {
            case 1:  return part == 'T' ? lblKpiTitle1 : part == 'V' ? lblKpiValue1 : lblKpiHint1;
            case 2:  return part == 'T' ? lblKpiTitle2 : part == 'V' ? lblKpiValue2 : lblKpiHint2;
            case 3:  return part == 'T' ? lblKpiTitle3 : part == 'V' ? lblKpiValue3 : lblKpiHint3;
            case 4:  return part == 'T' ? lblKpiTitle4 : part == 'V' ? lblKpiValue4 : lblKpiHint4;
            case 5:  return part == 'T' ? lblKpiTitle5 : part == 'V' ? lblKpiValue5 : lblKpiHint5;
            default: return part == 'T' ? lblKpiTitle6 : part == 'V' ? lblKpiValue6 : lblKpiHint6;
        }
    }

    private long countDeclarations(List<DeclarationOfInterests> list, DeclarationStatus status) {
        return list.stream().filter(d -> d.getStatus() == status).count();
    }

    private long countComplaints(ComplaintStatus status) {
        return countComplaints(Repositories.getInstance().getComplaintRepository().findAll(), status);
    }

    private long countComplaints(List<Complaint> list, ComplaintStatus status) {
        return list.stream().filter(c -> c.getStatus() == status).count();
    }

    private void setVisible(javafx.scene.Node node, boolean visible) {
        node.setManaged(visible);
        node.setVisible(visible);
    }

    private void setupDeclarationColumns() {
        colRecentAgent.setCellValueFactory(cd -> {
            DeclarationOfInterests d = cd.getValue();
            String name = d.getSubmittedBy() != null ? d.getSubmittedBy().getName() : "N/D";
            return new SimpleStringProperty(name);
        });
        colRecentYear.setCellValueFactory(cd ->
            new SimpleStringProperty(String.valueOf(cd.getValue().getReferenceYear())));
        colRecentType.setCellValueFactory(cd ->
            new SimpleStringProperty(cd.getValue().getDeclarationType() != null
                ? cd.getValue().getDeclarationType().toString() : "N/D"));
        colRecentStatus.setCellValueFactory(cd ->
            new SimpleStringProperty(cd.getValue().getStatus().toString()));
        colRecentDate.setCellValueFactory(cd ->
            new SimpleStringProperty(cd.getValue().getSubmissionDate() != null
                ? cd.getValue().getSubmissionDate().toString() : "N/D"));
    }

    private void setupComplaintColumns() {
        colCompCategory.setCellValueFactory(cd ->
            new SimpleStringProperty(cd.getValue().getCategory() != null
                ? cd.getValue().getCategory().toString() : "N/D"));
        colCompDate.setCellValueFactory(cd ->
            new SimpleStringProperty(cd.getValue().getSubmittedAt() != null
                ? cd.getValue().getSubmittedAt().toString() : "N/D"));
        colCompStatus.setCellValueFactory(cd ->
            new SimpleStringProperty(cd.getValue().getStatus() != null
                ? cd.getValue().getStatus().toString() : "N/D"));
        colCompResult.setCellValueFactory(cd ->
            new SimpleStringProperty(cd.getValue().getAssessmentResult() != null
                ? cd.getValue().getAssessmentResult().toString() : "—"));
    }
}
