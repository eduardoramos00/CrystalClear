package pt.ipp.isep.dei.ui.gui;

import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.ListView;
import javafx.scene.control.TextField;
import pt.ipp.isep.dei.controller.RegisterFunctionController;
import pt.ipp.isep.dei.domain.institution.Function;
import pt.ipp.isep.dei.repository.Repositories;

import java.net.URL;
import java.util.ResourceBundle;

public class RegisterFunctionFXController implements Initializable {

    @FXML
    private TextField tfName;
    @FXML
    private ListView<String> lvFunctions;

    private RegisterFunctionController ctrl;

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        ctrl = new RegisterFunctionController(Repositories.getInstance().getFunctionRepository());
        refreshList();
    }

    @FXML
    private void handleRegister() {
        String name = tfName.getText().trim();
        if (name.isEmpty()) {
            ToastManager.show(tfName, "Function name cannot be empty.", ToastManager.Type.WARNING);
            return;
        }
        try {
            Function fn = ctrl.register(name);
            ToastManager.show(tfName, "Function \"" + fn.getName() + "\" registered.", ToastManager.Type.SUCCESS);
            tfName.clear();
            refreshList();
        } catch (Exception e) {
            ToastManager.show(tfName, e.getMessage(), ToastManager.Type.ERROR);
        }
    }

    @FXML
    private void handleClear() {
        tfName.clear();
    }

    private void refreshList() {
        lvFunctions.getItems().clear();
        for (Function fn : Repositories.getInstance().getFunctionRepository().findAll()) {
            lvFunctions.getItems().add(fn.getName());
        }
    }
}
