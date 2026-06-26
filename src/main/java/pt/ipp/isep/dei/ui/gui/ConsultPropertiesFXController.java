package pt.ipp.isep.dei.ui.gui;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import pt.ipp.isep.dei.controller.ConsultPropertiesController;
import pt.ipp.isep.dei.domain.declaration.DeclarationOfInterests;
import pt.ipp.isep.dei.domain.declaration.item.AssetItem;
import pt.ipp.isep.dei.domain.declaration.item.RealEstate;
import pt.ipp.isep.dei.domain.enums.DeclarationStatus;
import pt.ipp.isep.dei.domain.user.Journalist;
import pt.ipp.isep.dei.domain.user.PoliticalAgent;
import pt.ipp.isep.dei.domain.user.User;
import pt.ipp.isep.dei.repository.Repositories;

import java.net.URL;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.ResourceBundle;

public class ConsultPropertiesFXController implements Initializable {

    @FXML private Label lblSubtitle;
    @FXML private Label lblPrivacyNote;
    @FXML private ComboBox<PoliticalAgent> cbAgent;
    @FXML private DatePicker dpDate;


    @FXML private VBox   resultCard;
    @FXML private Label  lblResultInfo;
    @FXML private TableView<RealEstate> tblProperties;
    @FXML private TableColumn<RealEstate, String> colDesc;
    @FXML private TableColumn<RealEstate, String> colType;
    @FXML private TableColumn<RealEstate, String> colParish;
    @FXML private TableColumn<RealEstate, String> colMunic;
    @FXML private TableColumn<RealEstate, String> colValue;
    @FXML private TableColumn<RealEstate, String> colAddr;

    private ConsultPropertiesController ctrl;
    private boolean isJournalist;

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        ctrl = new ConsultPropertiesController(
                Repositories.getInstance().getDeclarationOfInterestsRepository(),
                Repositories.getInstance().getPoliticalAgentRepository());

        User user = SessionManager.getInstance().getCurrentUser();
        isJournalist = user instanceof Journalist;

        if (!isJournalist) {
            lblPrivacyNote.setText("Privacy rule (BR20): As a Citizen, you can view property location and value, but exact addresses are hidden.");
            lblPrivacyNote.setManaged(true);
            lblPrivacyNote.setVisible(true);
            colAddr.setVisible(false);
        }

        List<PoliticalAgent> agents = ctrl.getAvailablePoliticalAgents();
        cbAgent.setItems(FXCollections.observableArrayList(agents));
        cbAgent.setConverter(new javafx.util.StringConverter<PoliticalAgent>() {
            @Override public String toString(PoliticalAgent a)   { return a == null ? "" : a.getName(); }
            @Override public PoliticalAgent fromString(String s) { return null; }
        });
        if (!agents.isEmpty()) cbAgent.getSelectionModel().selectFirst();
        dpDate.setValue(LocalDate.now());

        setupColumns();
    }

    @FXML
    private void handleSearch() {
        hideError();
        PoliticalAgent agent = cbAgent.getValue();
        LocalDate date = dpDate.getValue();

        if (agent == null) { showError("Please select a political agent."); return; }
        if (date == null)  { showError("Please select a reference date."); return; }

        List<RealEstate> properties = collectProperties(agent, date);
        tblProperties.setItems(FXCollections.observableArrayList(properties));
        lblResultInfo.setText(agent.getName() + " on " + date + "  —  " + properties.size() + " propert(y/ies)");
        resultCard.setManaged(true);
        resultCard.setVisible(true);
    }

    @FXML
    private void handleClear() {
        cbAgent.getSelectionModel().clearSelection();
        dpDate.setValue(LocalDate.now());
        resultCard.setManaged(false);
        resultCard.setVisible(false);
        hideError();
    }

    private List<RealEstate> collectProperties(PoliticalAgent agent, LocalDate date) {
        List<RealEstate> results = new ArrayList<>();
        for (DeclarationOfInterests decl : Repositories.getInstance().getDeclarationOfInterestsRepository().findAll()) {
            if (!decl.getSubmittedBy().equals(agent)) continue;
            if (decl.getStatus() != DeclarationStatus.VALIDATED) continue;
            if (decl.getSubmissionDate() == null || decl.getSubmissionDate().isAfter(date)) continue;
            if (decl.getAssetSection() == null) continue;
            for (AssetItem item : decl.getAssetSection().getItems()) {
                if (item instanceof RealEstate) results.add((RealEstate) item);
            }
        }
        return results;
    }

    private void setupColumns() {
        colDesc.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getDescription()));
        colType.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getAssetType() != null ? c.getValue().getAssetType().name() : "—"));
        colParish.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getParish() != null ? c.getValue().getParish().getName() : "—"));
        colMunic.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getMunicipality() != null ? c.getValue().getMunicipality().getName() : "—"));
        colValue.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getEstimatedValue() != null
                        ? String.format(Locale.ROOT, "%,.2f", c.getValue().getEstimatedValue().getAmount())
                        : "—"));
        colAddr.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getAddress()));
    }

    private void showError(String msg) { ToastManager.show(cbAgent, msg, ToastManager.Type.ERROR); }
    private void hideError() {}
}
