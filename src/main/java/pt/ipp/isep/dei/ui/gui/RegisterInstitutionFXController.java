package pt.ipp.isep.dei.ui.gui;

import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TextField;
import pt.ipp.isep.dei.controller.RegisterInstitutionController;
import pt.ipp.isep.dei.domain.enums.InstitutionType;
import pt.ipp.isep.dei.domain.institution.Institution;
import pt.ipp.isep.dei.domain.institution.Municipality;
import pt.ipp.isep.dei.domain.institution.Parish;
import pt.ipp.isep.dei.repository.Repositories;
import pt.ipp.isep.dei.service.LocationService;

import java.net.URL;
import java.util.ResourceBundle;

public class RegisterInstitutionFXController implements Initializable {

    @FXML private TextField tfName;
    @FXML private ComboBox<InstitutionType> cbType;
    @FXML private TextField tfTaxNumber;
    @FXML private TextField tfNature;
    @FXML private TextField tfAddress;
    @FXML private ComboBox<Municipality> cbMunicipality;
    @FXML private ComboBox<Parish> cbParish;

    private RegisterInstitutionController ctrl;
    private LocationService locationService;

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        locationService = new LocationService(
                Repositories.getInstance().getMunicipalityRepository(),
                Repositories.getInstance().getParishRepository());
        ctrl = new RegisterInstitutionController(
                Repositories.getInstance().getInstitutionRepository(), locationService);

        cbType.setItems(FXCollections.observableArrayList(ctrl.getInstitutionTypes()));
        cbType.getSelectionModel().selectFirst();

        MunicipalityParishPicker.setup(
                cbMunicipality, cbParish,
                Repositories.getInstance().getMunicipalityRepository(),
                Repositories.getInstance().getParishRepository());
    }

    @FXML
    private void handleRegister() {
        String name    = tfName.getText().trim();
        String taxNum  = tfTaxNumber.getText().trim();
        String nature  = tfNature.getText().trim();
        String address = tfAddress.getText().trim();
        InstitutionType type = cbType.getValue();

        Municipality municipality = MunicipalityParishPicker.resolveMunicipality(cbMunicipality, locationService);

        if (name.isEmpty() || taxNum.isEmpty() || nature.isEmpty()
                || address.isEmpty() || municipality == null) {
            ToastManager.show(tfName, "All fields except Parish are required.", ToastManager.Type.WARNING);
            return;
        }
        try {
            Parish parish = MunicipalityParishPicker.resolveParish(cbParish, municipality, locationService);
            Institution inst = ctrl.register(name, type, taxNum, nature, address, municipality, parish);
            ToastManager.show(tfName, "Institution \"" + inst.getName() + "\" registered successfully.", ToastManager.Type.SUCCESS);
            clearForm();
        } catch (Exception e) {
            ToastManager.show(tfName, e.getMessage(), ToastManager.Type.ERROR);
        }
    }

    @FXML
    private void handleClear() {
        clearForm();
    }

    private void clearForm() {
        tfName.clear();
        tfTaxNumber.clear();
        tfNature.clear();
        tfAddress.clear();
        cbType.getSelectionModel().selectFirst();
        MunicipalityParishPicker.reset(cbMunicipality, cbParish);
    }
}
