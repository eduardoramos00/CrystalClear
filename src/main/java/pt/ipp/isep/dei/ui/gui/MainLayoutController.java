package pt.ipp.isep.dei.ui.gui;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import pt.ipp.isep.dei.controller.AuthenticationController;
import pt.ipp.isep.dei.domain.user.Administrator;
import pt.ipp.isep.dei.domain.user.Citizen;
import pt.ipp.isep.dei.domain.user.EthicsCommitteeMember;
import pt.ipp.isep.dei.domain.user.Journalist;
import pt.ipp.isep.dei.domain.user.PoliticalAgent;
import pt.ipp.isep.dei.domain.user.User;
import pt.ipp.isep.dei.repository.Repositories;

import java.net.URL;
import java.util.ResourceBundle;

public class MainLayoutController implements Initializable {

    @FXML private BorderPane contentPane;
    @FXML private VBox       sidebar;
    @FXML private Label      lblUserName;
    @FXML private Label      lblUserRole;

    // Shared
    @FXML private Button btnDashboard;

    // Admin
    @FXML private Button btnRequests;
    @FXML private Button btnRegInstitution;
    @FXML private Button btnRegFunction;
    @FXML private Button btnExportDatasets;

    // Ethics Committee
    @FXML private Button btnValidate;
    @FXML private Button btnAllDeclarations;
    @FXML private Button btnIntegratedSit;
    @FXML private Button btnViewComplaints;

    // Political Agent
    @FXML private Button btnListInstitutions;
    @FXML private Button btnSubmitDecl;
    @FXML private Button btnMyDeclarations;

    // Journalist
    @FXML private Button btnAnalyseIncome;
    @FXML private Button btnConsultProps;

    // Citizen
    @FXML private Button btnSubmitComplaint;
    @FXML private Button btnCitizenProps;
    @FXML private Button btnNotifications;
    @FXML private Button btnAgentNotifications;

    private Button activeButton;

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        User user = SessionManager.getInstance().getCurrentUser();
        if (user != null) {
            lblUserName.setText(user.getName());
            lblUserRole.setText(resolveRole(user));
        }
        configureNavForRole(user);
        refreshNotificationBadge();
        showDashboard();
    }

    private void configureNavForRole(User user) {
        hideAll();
        if (user instanceof Administrator) {
            show(btnRequests);
            show(btnRegInstitution);
            show(btnRegFunction);
            show(btnExportDatasets);
        } else if (user instanceof EthicsCommitteeMember) {
            show(btnValidate);
            show(btnAllDeclarations);
            show(btnIntegratedSit);
            show(btnViewComplaints);
        } else if (user instanceof PoliticalAgent) {
            show(btnListInstitutions);
            show(btnSubmitDecl);
            show(btnMyDeclarations);
            show(btnAgentNotifications);
        } else if (user instanceof Journalist) {
            show(btnAnalyseIncome);
            show(btnConsultProps);
        } else if (user instanceof Citizen) {
            show(btnSubmitComplaint);
            show(btnCitizenProps);
            show(btnNotifications);
        }
    }

    private void hideAll() {
        hide(btnRequests);
        hide(btnRegInstitution);
        hide(btnRegFunction);
        hide(btnExportDatasets);
        hide(btnValidate);
        hide(btnAllDeclarations);
        hide(btnIntegratedSit);
        hide(btnViewComplaints);
        hide(btnListInstitutions);
        hide(btnSubmitDecl);
        hide(btnMyDeclarations);
        hide(btnAnalyseIncome);
        hide(btnConsultProps);
        hide(btnSubmitComplaint);
        hide(btnCitizenProps);
        hide(btnNotifications);
        hide(btnAgentNotifications);
    }

    private static void show(Button btn) {
        btn.setManaged(true);
        btn.setVisible(true);
    }

    private static void hide(Button btn) {
        btn.setManaged(false);
        btn.setVisible(false);
    }

    // --- Navigation actions ---

    @FXML private void showDashboard()            { loadView("Dashboard.fxml",           btnDashboard);       }
    @FXML private void showRequests()             { loadView("ReviewRequests.fxml",       btnRequests);        }
    @FXML private void showRegisterInstitution()  { loadView("RegisterInstitution.fxml",  btnRegInstitution);  }
    @FXML private void showRegisterFunction()     { loadView("RegisterFunction.fxml",     btnRegFunction);     }
    @FXML private void showExportDatasets()       { loadView("ExportDatasets.fxml",       btnExportDatasets);  }
    @FXML private void showValidate()             { loadView("ValidateDeclaration.fxml",  btnValidate);        }
    @FXML private void showDeclarations()         { loadView("Declarations.fxml",         btnAllDeclarations); }
    @FXML private void showIntegratedSituation()  { loadView("IntegratedSituation.fxml",  btnIntegratedSit);   }
    @FXML private void showViewComplaints()       { loadView("ViewComplaints.fxml",       btnViewComplaints);  }
    @FXML private void showListInstitutions()     { loadView("ListInstitutions.fxml",     btnListInstitutions);}
    @FXML private void showSubmitDeclaration()    { loadView("SubmitDeclaration.fxml",    btnSubmitDecl);      }
    @FXML private void showMyDeclarations()       { loadView("MyDeclarations.fxml",       btnMyDeclarations);  }
    @FXML private void showAnalyseIncome()        { loadView("AnalyseIncome.fxml",        btnAnalyseIncome);   }
    @FXML private void showConsultProperties()    { loadView("ConsultProperties.fxml",    btnConsultProps);    }
    @FXML private void showSubmitComplaint()  { loadView("SubmitComplaint.fxml",   btnSubmitComplaint); }
    @FXML private void showCitizenProperties() { loadView("ConsultProperties.fxml", btnCitizenProps);    }
    @FXML private void showNotifications()    { loadView("MyNotifications.fxml",   btnNotifications); refreshNotificationBadge(); }

    @FXML
    private void handleLogout() {
        new AuthenticationController().doLogout();
        SessionManager.getInstance().clear();
        try {
            FXMLLoader loader = new FXMLLoader(
                getClass().getResource("/pt/ipp/isep/dei/ui/gui/Login.fxml"));
            Scene scene = new Scene(loader.load(), 1280, 760);
            scene.getStylesheets().add(
                getClass().getResource("/pt/ipp/isep/dei/ui/gui/styles.css").toExternalForm());
            Stage stage = (Stage) contentPane.getScene().getWindow();
            stage.setScene(scene);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void loadView(String fxmlFile, Button btn) {
        try {
            if (activeButton != null) activeButton.getStyleClass().remove("nav-active");
            activeButton = btn;
            if (btn != null) btn.getStyleClass().add("nav-active");

            FXMLLoader loader = new FXMLLoader(
                getClass().getResource("/pt/ipp/isep/dei/ui/gui/" + fxmlFile));
            Node view = loader.load();
            contentPane.setCenter(view);
            refreshNotificationBadge();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    void refreshNotificationBadge() {
        User user = SessionManager.getInstance().getCurrentUser();
        if (user == null) return;
        long unread = Repositories.getInstance()
                .getNotificationRepository().countUnreadByUser(user);
        String label = unread > 0 ? "  Notifications (" + unread + ")" : "  Notifications";
        if (user instanceof Citizen)        btnNotifications.setText(label);
        if (user instanceof PoliticalAgent) btnAgentNotifications.setText(label);
    }

    private String resolveRole(User user) {
        if (user instanceof Administrator)         return "Administrator";
        if (user instanceof EthicsCommitteeMember) return "Ethics Committee";
        if (user instanceof PoliticalAgent)        return "Political Agent";
        if (user instanceof Journalist)            return "Journalist";
        if (user instanceof Citizen)               return "Citizen";
        return user.getClass().getSimpleName();
    }
}
