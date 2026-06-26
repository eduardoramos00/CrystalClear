package pt.ipp.isep.dei.ui.gui;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import pt.ipp.isep.dei.controller.ReviewRequestController;
import pt.ipp.isep.dei.domain.registration.RegistrationRequest;
import pt.ipp.isep.dei.domain.user.Administrator;
import pt.ipp.isep.dei.domain.user.User;
import pt.ipp.isep.dei.repository.Repositories;

import java.net.URL;
import java.util.List;
import java.util.ResourceBundle;

public class ReviewRequestsFXController implements Initializable {

    @FXML
    private Label accessDeniedLabel;
    @FXML
    private VBox mainContent;
    @FXML
    private Label lblPendingCount;

    @FXML
    private TableView<RegistrationRequest> requestsTable;
    @FXML
    private TableColumn<RegistrationRequest, String> colName;
    @FXML
    private TableColumn<RegistrationRequest, String> colEmail;
    @FXML
    private TableColumn<RegistrationRequest, String> colRole;
    @FXML
    private TableColumn<RegistrationRequest, String> colDate;
    @FXML
    private TableColumn<RegistrationRequest, String> colStatus;

    @FXML
    private VBox actionPanel;
    @FXML
    private Label selName;
    @FXML
    private Label selEmail;
    @FXML
    private Label selRole;
    @FXML
    private VBox rejectForm;
    @FXML
    private TextField reasonField;

    private ReviewRequestController controller;
    private RegistrationRequest selectedRequest;

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        User user = SessionManager.getInstance().getCurrentUser();
        if (!(user instanceof Administrator)) {
            accessDeniedLabel.setManaged(true);
            accessDeniedLabel.setVisible(true);
            mainContent.setManaged(false);
            mainContent.setVisible(false);
            return;
        }
        controller = new ReviewRequestController(
                Repositories.getInstance().getRegistrationRequestRepository(),
                Repositories.getInstance().getUserRepository());
        setupColumns();
        loadRequests();
        requestsTable.getSelectionModel().selectedItemProperty().addListener(
                (obs, old, newVal) -> onRequestSelected(newVal));
    }

    @FXML
    private void handleRefresh() {
        loadRequests();
    }

    @FXML
    private void handleApprove() {
        if (selectedRequest == null) return;
        selectInController();
        controller.approveSelected();
        ToastManager.show(requestsTable, selectedRequest.getName() + " approved.", ToastManager.Type.SUCCESS);
        selectedRequest = null;
        loadRequests();
        hideActionPanel();
    }

    @FXML
    private void handleRejectToggle() {
        rejectForm.setManaged(true);
        rejectForm.setVisible(true);
    }

    @FXML
    private void handleConfirmReject() {
        String reason = reasonField.getText() == null ? "" : reasonField.getText().trim();
        if (reason.isEmpty()) {
            ToastManager.show(reasonField, "A rejection reason is required.", ToastManager.Type.WARNING);
            return;
        }
        String name = selectedRequest.getName();
        selectInController();
        controller.rejectSelected(reason);
        ToastManager.show(requestsTable, name + " rejected.", ToastManager.Type.INFO);
        selectedRequest = null;
        loadRequests();
        hideActionPanel();
    }

    @FXML
    private void handleCancelReject() {
        rejectForm.setManaged(false);
        rejectForm.setVisible(false);
        reasonField.clear();
    }

    @FXML
    private void handleCancel() {
        requestsTable.getSelectionModel().clearSelection();
        hideActionPanel();
    }

    private void loadRequests() {
        List<RegistrationRequest> pending = controller.getPendingRequests();
        requestsTable.setItems(FXCollections.observableArrayList(pending));
        lblPendingCount.setText(pending.size() + " pending");
    }

    private void onRequestSelected(RegistrationRequest r) {
        if (r == null) {
            hideActionPanel();
            return;
        }
        selectedRequest = r;
        selName.setText(r.getName());
        selEmail.setText(r.getEmail());
        selRole.setText(r.getRole().toString());
        rejectForm.setManaged(false);
        rejectForm.setVisible(false);
        reasonField.clear();
        actionPanel.setManaged(true);
        actionPanel.setVisible(true);
    }

    private void selectInController() {
        List<RegistrationRequest> pending = controller.getPendingRequests();
        int idx = pending.indexOf(selectedRequest);
        if (idx >= 0) controller.selectRequest(idx);
    }

    private void hideActionPanel() {
        actionPanel.setManaged(false);
        actionPanel.setVisible(false);
        selectedRequest = null;
    }

    private void setupColumns() {
        colName.setCellValueFactory(cd -> new SimpleStringProperty(cd.getValue().getName()));
        colEmail.setCellValueFactory(cd -> new SimpleStringProperty(cd.getValue().getEmail()));
        colRole.setCellValueFactory(cd -> new SimpleStringProperty(cd.getValue().getRole().toString()));
        colDate.setCellValueFactory(cd -> new SimpleStringProperty(
                cd.getValue().getRequestedAt() != null ? cd.getValue().getRequestedAt().toString() : "N/D"));
        colStatus.setCellValueFactory(cd -> new SimpleStringProperty(cd.getValue().getStatus().toString()));
    }
}
