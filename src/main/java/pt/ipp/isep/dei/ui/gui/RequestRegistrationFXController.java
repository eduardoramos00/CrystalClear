package pt.ipp.isep.dei.ui.gui;

import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Scene;
import javafx.scene.control.ComboBox;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import pt.ipp.isep.dei.controller.RegisterUserController;
import pt.ipp.isep.dei.domain.utils.NifValidator;
import pt.ipp.isep.dei.domain.enums.PoliticalRole;
import pt.ipp.isep.dei.domain.enums.UserRole;
import pt.ipp.isep.dei.domain.institution.Institution;
import pt.ipp.isep.dei.domain.user.User;
import pt.ipp.isep.dei.dto.RegistrationRequestDTO;
import pt.ipp.isep.dei.repository.Repositories;

import java.net.URL;
import java.util.List;
import java.util.ResourceBundle;

public class RequestRegistrationFXController implements Initializable {

    @FXML private TextField      tfName;
    @FXML private TextField      tfEmail;
    @FXML private PasswordField  pfPassword;
    @FXML private ComboBox<UserRole> cbRole;

    @FXML private VBox  paneNationalId;
    @FXML private TextField tfNationalId;
    @FXML private VBox  panePressCard;
    @FXML private TextField tfPressCard;
    @FXML private VBox  panePoliticalAgent;
    @FXML private ComboBox<PoliticalRole> cbPoliticalRole;
    @FXML private ComboBox<Institution>   cbInstitution;

    private RegisterUserController ctrl;

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        Repositories repos = Repositories.getInstance();
        ctrl = new RegisterUserController(repos.getInstitutionRepository(), repos.getRegistrationRequestRepository(), repos.getUserRepository());

        cbRole.setItems(FXCollections.observableArrayList(UserRole.values()));
        cbRole.getSelectionModel().selectFirst();
        cbRole.valueProperty().addListener((obs, old, val) -> onRoleChanged(val));

        cbPoliticalRole.setItems(FXCollections.observableArrayList(PoliticalRole.values()));
        cbPoliticalRole.getSelectionModel().selectFirst();

        List<Institution> institutions = ctrl.getInstitutions();
        cbInstitution.setItems(FXCollections.observableArrayList(institutions));
        cbInstitution.setConverter(new javafx.util.StringConverter<Institution>() {
            @Override public String toString(Institution i)  { return i == null ? "" : i.getName(); }
            @Override public Institution fromString(String s){ return null; }
        });
        if (!institutions.isEmpty()) cbInstitution.getSelectionModel().selectFirst();

        onRoleChanged(cbRole.getValue());
    }

    private void onRoleChanged(UserRole role) {
        hideAll();
        if (role == null) return;
        switch (role) {
            case CITIZEN:        show(paneNationalId); break;
            case JOURNALIST:     show(panePressCard); break;
            case POLITICAL_AGENT: show(paneNationalId); show(panePoliticalAgent); break;
            default: break;
        }
    }

    private void show(VBox pane) { pane.setVisible(true); pane.setManaged(true); }
    private void hide(VBox pane) { pane.setVisible(false); pane.setManaged(false); }
    private void hideAll() { hide(paneNationalId); hide(panePressCard); hide(panePoliticalAgent); }

    @FXML
    private void handleSubmit() {
        String name     = tfName.getText().trim();
        String email    = tfEmail.getText().trim();
        String password = pfPassword.getText();
        UserRole role   = cbRole.getValue();

        if (name.isEmpty() || email.isEmpty() || password.isEmpty() || role == null) {
            ToastManager.show(tfName, "Name, email, password and role are required.", ToastManager.Type.WARNING);
            return;
        }
        try {
            User.validatePassword(password);
        } catch (IllegalArgumentException e) {
            ToastManager.show(pfPassword, "Invalid password — " + e.getMessage(), ToastManager.Type.ERROR);
            return;
        }

        RegistrationRequestDTO dto = new RegistrationRequestDTO();
        dto.setName(name); dto.setEmail(email); dto.setPassword(password); dto.setRole(role);

        switch (role) {
            case CITIZEN: {
                String nid = tfNationalId.getText().trim();
                if (nid.isEmpty()) { ToastManager.show(tfNationalId, "National ID (NIF) is required for Citizens.", ToastManager.Type.WARNING); return; }
                if (!NifValidator.isValid(nid)) { ToastManager.show(tfNationalId, "NIF inválido. Deve ter 9 dígitos e passar o algoritmo de verificação AT.", ToastManager.Type.ERROR); return; }
                dto.setNationalIdNumber(nid);
                break;
            }
            case JOURNALIST: {
                String pc = tfPressCard.getText().trim();
                if (pc.isEmpty()) { ToastManager.show(tfPressCard, "Press card number is required.", ToastManager.Type.WARNING); return; }
                dto.setPressCardNumber(pc);
                break;
            }
            case POLITICAL_AGENT: {
                String nid2 = tfNationalId.getText().trim();
                if (nid2.isEmpty()) { ToastManager.show(tfNationalId, "National ID (NIF) is required.", ToastManager.Type.WARNING); return; }
                if (!NifValidator.isValid(nid2)) { ToastManager.show(tfNationalId, "NIF inválido. Deve ter 9 dígitos e passar o algoritmo de verificação AT.", ToastManager.Type.ERROR); return; }
                dto.setNationalIdNumber(nid2);
                if (cbPoliticalRole.getValue() == null) { ToastManager.show(cbPoliticalRole, "Please select a political role.", ToastManager.Type.WARNING); return; }
                dto.setPoliticalRole(cbPoliticalRole.getValue());
                if (cbInstitution.getValue() == null) { ToastManager.show(cbInstitution, "Please select an institution.", ToastManager.Type.WARNING); return; }
                dto.setElectedAt(cbInstitution.getValue());
                break;
            }
            default: break;
        }

        try {
            ctrl.submitRequest(dto);
            ToastManager.show(tfName, "Registration request submitted. An administrator will review it.", ToastManager.Type.SUCCESS);
            clearForm();
        } catch (Exception e) {
            ToastManager.show(tfName, e.getMessage(), ToastManager.Type.ERROR);
        }
    }

    @FXML
    private void handleBackToLogin() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/pt/ipp/isep/dei/ui/gui/Login.fxml"));
            Scene scene = new Scene(loader.load(), 1280, 760);
            scene.getStylesheets().add(getClass().getResource("/pt/ipp/isep/dei/ui/gui/styles.css").toExternalForm());
            ((Stage) tfName.getScene().getWindow()).setScene(scene);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void clearForm() {
        tfName.clear(); tfEmail.clear(); pfPassword.clear();
        tfNationalId.clear(); tfPressCard.clear();
        cbRole.getSelectionModel().selectFirst();
    }
}
