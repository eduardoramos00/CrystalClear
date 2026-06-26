package pt.ipp.isep.dei.ui.gui;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import pt.ipp.isep.dei.controller.ConsultIntegratedSituationController;
import pt.ipp.isep.dei.domain.declaration.item.AssetItem;
import pt.ipp.isep.dei.domain.declaration.item.BusinessParticipationItem;
import pt.ipp.isep.dei.domain.declaration.item.FamilyMember;
import pt.ipp.isep.dei.domain.declaration.item.IncomeItem;
import pt.ipp.isep.dei.domain.declaration.item.ProfessionalPositionItem;
import pt.ipp.isep.dei.domain.declaration.item.RealEstate;
import pt.ipp.isep.dei.domain.declaration.item.Vehicle;
import pt.ipp.isep.dei.domain.user.PoliticalAgent;
import pt.ipp.isep.dei.dto.IntegratedSituationDTO;
import pt.ipp.isep.dei.repository.Repositories;
import pt.ipp.isep.dei.service.IntegratedSituationService;

import java.net.URL;
import java.time.LocalDate;
import java.util.List;
import java.util.Locale;
import java.util.ResourceBundle;

public class IntegratedSituationFXController implements Initializable {

    @FXML private ComboBox<PoliticalAgent> cbAgent;
    @FXML private DatePicker dpDate;

    @FXML private ScrollPane resultPane;
    @FXML private Label lblAgentName;
    @FXML private Label lblAgentId;
    @FXML private Label lblRefDate;
    @FXML private Label lblSrcDecls;
    @FXML private Label lblKpiPos;
    @FXML private Label lblKpiInc;
    @FXML private Label lblKpiAss;
    @FXML private Label lblKpiPar;

    @FXML private TableView<ProfessionalPositionItem>  tblPositions;
    @FXML private TableColumn<ProfessionalPositionItem, String> colPosType;
    @FXML private TableColumn<ProfessionalPositionItem, String> colPosInst;
    @FXML private TableColumn<ProfessionalPositionItem, String> colPosStart;
    @FXML private TableColumn<ProfessionalPositionItem, String> colPosEnd;
    @FXML private TableColumn<ProfessionalPositionItem, String> colPosPay;

    @FXML private TableView<IncomeItem>  tblIncomes;
    @FXML private TableColumn<IncomeItem, String> colIncSrc;
    @FXML private TableColumn<IncomeItem, String> colIncDesc;
    @FXML private TableColumn<IncomeItem, String> colIncAmt;
    @FXML private TableColumn<IncomeItem, String> colIncStart;
    @FXML private TableColumn<IncomeItem, String> colIncEnd;

    @FXML private TableView<AssetItem>  tblAssets;
    @FXML private TableColumn<AssetItem, String> colAssType;
    @FXML private TableColumn<AssetItem, String> colAssDesc;
    @FXML private TableColumn<AssetItem, String> colAssVal;
    @FXML private TableColumn<AssetItem, String> colAssDate;

    @FXML private TableView<BusinessParticipationItem>  tblParts;
    @FXML private TableColumn<BusinessParticipationItem, String> colParComp;
    @FXML private TableColumn<BusinessParticipationItem, String> colParType;
    @FXML private TableColumn<BusinessParticipationItem, String> colParStake;
    @FXML private TableColumn<BusinessParticipationItem, String> colParMkt;

    @FXML private Label lblKpiHousehold;
    @FXML private TableView<FamilyMember>  tblHousehold;
    @FXML private TableColumn<FamilyMember, String> colHhName;
    @FXML private TableColumn<FamilyMember, String> colHhRelationship;
    @FXML private TableColumn<FamilyMember, String> colHhBirth;

    private ConsultIntegratedSituationController ctrl;

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        ctrl = new ConsultIntegratedSituationController(
                Repositories.getInstance().getPoliticalAgentRepository(),
                Repositories.getInstance().getDeclarationOfInterestsRepository(),
                new IntegratedSituationService());

        List<PoliticalAgent> agents = ctrl.getAvailablePoliticalAgents();
        cbAgent.setItems(FXCollections.observableArrayList(agents));
        cbAgent.setConverter(new javafx.util.StringConverter<PoliticalAgent>() {
            @Override public String toString(PoliticalAgent a)   { return a == null ? "" : a.getName(); }
            @Override public PoliticalAgent fromString(String s) { return null; }
        });
        if (!agents.isEmpty()) cbAgent.getSelectionModel().selectFirst();
        dpDate.setValue(LocalDate.now());

        setupTableColumns();
    }

    @FXML
    private void handleGenerate() {
        hideError();
        PoliticalAgent agent = cbAgent.getValue();
        LocalDate date = dpDate.getValue();

        if (agent == null) { showError("Please select a political agent."); return; }
        if (date == null)  { showError("Please select a reference date."); return; }

        try {
            IntegratedSituationDTO dto = ctrl.getIntegratedSituation(agent, date);

            lblAgentName.setText(dto.getAgentName());
            lblAgentId.setText(dto.getAgentNationalIdNumber());
            lblRefDate.setText(dto.getReferenceDate().toString());
            lblSrcDecls.setText(dto.getSourceDeclarationCount() + " validated declaration(s)");

            lblKpiPos.setText(String.valueOf(dto.getActivePositions().size()));
            lblKpiInc.setText(formatMoney(dto.getTotalIncomeAmount()));
            lblKpiAss.setText(formatMoney(dto.getTotalAssetsEstimatedValue()));
            lblKpiPar.setText(formatMoney(dto.getTotalParticipationsMarketValue()));

            lblKpiHousehold.setText(String.valueOf(dto.getHouseholdMembers().size()));

            tblPositions.setItems(FXCollections.observableArrayList(dto.getActivePositions()));
            tblIncomes.setItems(FXCollections.observableArrayList(dto.getActiveIncomes()));
            tblAssets.setItems(FXCollections.observableArrayList(dto.getActiveAssets()));
            tblParts.setItems(FXCollections.observableArrayList(dto.getActiveParticipations()));
            tblHousehold.setItems(FXCollections.observableArrayList(dto.getHouseholdMembers()));

            resultPane.setManaged(true);
            resultPane.setVisible(true);
        } catch (Exception e) {
            showError(e.getMessage());
        }
    }

    @FXML
    private void handleClear() {
        cbAgent.getSelectionModel().clearSelection();
        dpDate.setValue(LocalDate.now());
        resultPane.setManaged(false);
        resultPane.setVisible(false);
        hideError();
    }

    private void setupTableColumns() {
        colPosType.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getPositionType() != null ? c.getValue().getPositionType().name() : "—"));
        colPosInst.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getInstitution() != null ? c.getValue().getInstitution().getName() : "—"));
        colPosStart.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getStartDate() != null ? c.getValue().getStartDate().toString() : "—"));
        colPosEnd.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getEndDate() != null ? c.getValue().getEndDate().toString() : "ongoing"));
        colPosPay.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getPayment() != null ? formatMoney(c.getValue().getPayment().getAmount()) : "—"));

        colIncSrc.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getSource() != null ? c.getValue().getSource().name() : "—"));
        colIncDesc.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getDescription()));
        colIncAmt.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getAmount() != null ? formatMoney(c.getValue().getAmount().getAmount()) : "—"));
        colIncStart.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getStartDate() != null ? c.getValue().getStartDate().toString() : "—"));
        colIncEnd.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getEndDate() != null ? c.getValue().getEndDate().toString() : "ongoing"));

        colAssType.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue() instanceof RealEstate ? "Real Estate"
                : c.getValue() instanceof Vehicle ? "Vehicle" : "—"));
        colAssDesc.setCellValueFactory(c -> {
            AssetItem a = c.getValue();
            if (a instanceof RealEstate) return new SimpleStringProperty(((RealEstate) a).getDescription());
            if (a instanceof Vehicle)    return new SimpleStringProperty(((Vehicle) a).getDescription());
            return new SimpleStringProperty("—");
        });
        colAssVal.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getEstimatedValue() != null ? formatMoney(c.getValue().getEstimatedValue().getAmount()) : "—"));
        colAssDate.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getAcquisitionDate() != null ? c.getValue().getAcquisitionDate().toString() : "—"));

        colParComp.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getInstitution() != null ? c.getValue().getInstitution().getName() : "—"));
        colParType.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getParticipationType() != null ? c.getValue().getParticipationType().name() : "—"));
        colParStake.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getPercentageStake() != null ? c.getValue().getPercentageStake() + "%" : "—"));
        colParMkt.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getMarketValue() != null ? formatMoney(c.getValue().getMarketValue().getAmount()) : "—"));

        colHhName.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getName()));
        colHhRelationship.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getFamilyRelationshipType() != null ? c.getValue().getFamilyRelationshipType().name() : "—"));
        colHhBirth.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getBirthDate() != null ? c.getValue().getBirthDate().toString() : "—"));
    }

    private String formatMoney(double amount) {
        return String.format(Locale.ROOT, "%,.2f", amount);
    }

    private void showError(String msg) { ToastManager.show(cbAgent, msg, ToastManager.Type.ERROR); }
    private void hideError() {}
}
