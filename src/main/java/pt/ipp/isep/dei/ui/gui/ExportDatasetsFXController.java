package pt.ipp.isep.dei.ui.gui;

import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.stage.FileChooser;
import pt.ipp.isep.dei.controller.ExportDeclarationDatasetController;
import pt.ipp.isep.dei.controller.ExportFamilyNetworkController;
import pt.ipp.isep.dei.controller.ExportHoldingsDatasetController;
import pt.ipp.isep.dei.repository.Repositories;
import pt.ipp.isep.dei.service.ExportDeclarationDatasetService;
import pt.ipp.isep.dei.service.ExportHoldingsDatasetService;

import java.io.File;
import java.net.URL;
import java.nio.file.Path;
import java.util.ResourceBundle;

public class ExportDatasetsFXController implements Initializable {

    @FXML
    private Label lblDeclCount;
    @FXML
    private Label lblHoldCount;
    @FXML
    private Button btnExportDecl;
    @FXML
    private Button btnExportHold;
    @FXML
    private Button btnExportEntities;
    @FXML
    private Button btnExportRel;
    @FXML
    private Button btnExportFamily;

    private ExportDeclarationDatasetController declCtrl;
    private ExportHoldingsDatasetController holdCtrl;
    private ExportFamilyNetworkController familyCtrl;

    private File pendingEntitiesFile;
    private File pendingRelFile;

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        Repositories repos = Repositories.getInstance();
        declCtrl = new ExportDeclarationDatasetController(repos.getDeclarationOfInterestsRepository(), new ExportDeclarationDatasetService());
        holdCtrl = new ExportHoldingsDatasetController(repos.getDeclarationOfInterestsRepository(), new ExportHoldingsDatasetService());
        familyCtrl = new ExportFamilyNetworkController(repos.getDeclarationOfInterestsRepository());

        long total = repos.getDeclarationOfInterestsRepository().findAll().size();
        lblDeclCount.setText(total + " declarations in system");
        lblHoldCount.setText(total + " declarations in system");
    }

    @FXML
    private void handleExportDecl() {
        File f = saveDialog("declarations_dataset.csv", "Declaration Dataset — Table 2");
        if (f == null) return;
        try {
            int rows = declCtrl.export(Path.of(f.getAbsolutePath()));
            ToastManager.show(btnExportDecl, "Exported " + rows + " row(s) to " + f.getName(), ToastManager.Type.SUCCESS);
        } catch (Exception e) {
            ToastManager.show(btnExportDecl, "Export failed: " + e.getMessage(), ToastManager.Type.ERROR);
        }
    }

    @FXML
    private void handleExportHold() {
        File f = saveDialog("holdings_dataset.csv", "Holdings Dataset — Table 3");
        if (f == null) return;
        try {
            int rows = holdCtrl.export(Path.of(f.getAbsolutePath()));
            ToastManager.show(btnExportHold, "Exported " + rows + " row(s) to " + f.getName(), ToastManager.Type.SUCCESS);
        } catch (Exception e) {
            ToastManager.show(btnExportHold, "Export failed: " + e.getMessage(), ToastManager.Type.ERROR);
        }
    }

    @FXML
    private void handleExportEntities() {
        pendingEntitiesFile = saveDialog("entities.csv", "Family Network — Entities");
        if (pendingEntitiesFile != null) {
            ToastManager.show(btnExportEntities, "Entities path set: " + pendingEntitiesFile.getName(), ToastManager.Type.INFO);
        }
    }

    @FXML
    private void handleExportRel() {
        pendingRelFile = saveDialog("relationships.csv", "Family Network — Relationships");
        if (pendingRelFile != null) {
            ToastManager.show(btnExportRel, "Relationships path set: " + pendingRelFile.getName(), ToastManager.Type.INFO);
        }
    }

    @FXML
    private void handleExportFamily() {
        if (pendingEntitiesFile == null && pendingRelFile == null) {
            pendingEntitiesFile = saveDialog("entities.csv", "Family Network — Entities");
            if (pendingEntitiesFile == null) return;
            pendingRelFile = saveDialog("relationships.csv", "Family Network — Relationships");
            if (pendingRelFile == null) {
                pendingEntitiesFile = null;
                return;
            }
        } else if (pendingEntitiesFile == null) {
            pendingEntitiesFile = saveDialog("entities.csv", "Family Network — Entities");
            if (pendingEntitiesFile == null) return;
        } else if (pendingRelFile == null) {
            pendingRelFile = saveDialog("relationships.csv", "Family Network — Relationships");
            if (pendingRelFile == null) return;
        }
        try {
            int[] counts = familyCtrl.export(
                    Path.of(pendingEntitiesFile.getAbsolutePath()),
                    Path.of(pendingRelFile.getAbsolutePath()));
            ToastManager.show(btnExportFamily,
                    "Entities: " + counts[0] + " rows, Relationships: " + counts[1] + " rows exported",
                    ToastManager.Type.SUCCESS);
            pendingEntitiesFile = null;
            pendingRelFile = null;
        } catch (Exception e) {
            ToastManager.show(btnExportFamily, "Export failed: " + e.getMessage(), ToastManager.Type.ERROR);
        }
    }

    private File saveDialog(String fileName, String title) {
        FileChooser chooser = new FileChooser();
        chooser.setTitle(title);
        chooser.setInitialFileName(fileName);
        chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("CSV Files", "*.csv"));
        return chooser.showSaveDialog(btnExportDecl.getScene().getWindow());
    }
}
