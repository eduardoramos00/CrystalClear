package pt.ipp.isep.dei.ui.gui;

import javafx.beans.property.SimpleStringProperty;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import pt.ipp.isep.dei.controller.ListInstitutionsController;
import pt.ipp.isep.dei.domain.enums.InstitutionType;
import pt.ipp.isep.dei.domain.institution.Institution;
import pt.ipp.isep.dei.repository.Repositories;

import java.net.URL;
import java.util.List;
import java.util.Map;
import java.util.ResourceBundle;

public class ListInstitutionsFXController implements Initializable {

    @FXML private TableView<Institution> tblInstitutions;
    @FXML private TableColumn<Institution, String> colType;
    @FXML private TableColumn<Institution, String> colName;
    @FXML private TableColumn<Institution, String> colNature;
    @FXML private TableColumn<Institution, String> colMunicipality;
    @FXML private Label lblCount;

    private ListInstitutionsController ctrl;

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        ctrl = new ListInstitutionsController(Repositories.getInstance().getInstitutionRepository());

        colType.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getInstitutionType() != null ? c.getValue().getInstitutionType().name() : "—"));
        colName.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getName()));
        colNature.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getNature() != null ? c.getValue().getNature() : "—"));
        colMunicipality.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getMunicipality() != null ? c.getValue().getMunicipality().getName() : "—"));

        loadData();
    }

    @FXML
    private void handleRefresh() {
        loadData();
    }

    private void loadData() {
        tblInstitutions.getItems().clear();
        Map<InstitutionType, List<Institution>> grouped = ctrl.listGroupedByTypeSorted();
        int total = 0;
        for (InstitutionType type : InstitutionType.values()) {
            List<Institution> list = grouped.get(type);
            if (list != null) {
                tblInstitutions.getItems().addAll(list);
                total += list.size();
            }
        }
        lblCount.setText(total + " institution(s)");
    }
}
