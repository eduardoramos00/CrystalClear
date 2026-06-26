package pt.ipp.isep.dei.ui.gui;

import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import pt.ipp.isep.dei.controller.SubmitDeclarationController;
import pt.ipp.isep.dei.domain.declaration.DeclarationOfInterests;
import pt.ipp.isep.dei.domain.declaration.item.*;
import pt.ipp.isep.dei.domain.enums.*;
import pt.ipp.isep.dei.domain.institution.Function;
import pt.ipp.isep.dei.domain.institution.Institution;
import pt.ipp.isep.dei.domain.institution.Municipality;
import pt.ipp.isep.dei.domain.institution.Parish;
import pt.ipp.isep.dei.domain.mandate.Mandate;
import pt.ipp.isep.dei.domain.user.PoliticalAgent;
import pt.ipp.isep.dei.domain.user.User;
import pt.ipp.isep.dei.domain.utils.Money;
import pt.ipp.isep.dei.dto.DeclarationSummaryDTO;
import pt.ipp.isep.dei.repository.Repositories;
import pt.ipp.isep.dei.service.DeclarationSubmissionService.ImportedItemsData;
import pt.ipp.isep.dei.service.LocationService;

import java.net.URL;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.ResourceBundle;

/**
 * JavaFX controller for the Submit Declaration of Interests screen (US06).
 * Supports mandate selection, optional import from a previous declaration (AC2),
 * and the five declaration sections including household (AC1).
 */
public class SubmitDeclarationFXController implements Initializable {

    private final List<ProfessionalPositionItem> positions = new ArrayList<>();
    private final List<IncomeItem> incomes = new ArrayList<>();
    private final List<AssetItem> assets = new ArrayList<>();
    private final List<BusinessParticipationItem> participations = new ArrayList<>();
    private final List<FamilyMember> familyMembers = new ArrayList<>();
    // ── Header ──────────────────────────────────────────────────────────────
    @FXML
    private ComboBox<Mandate> cbMandate;
    @FXML
    private ComboBox<DeclarationType> cbDeclType;
    @FXML
    private TextField tfYear;
    @FXML
    private Label lblFeedback;
    @FXML
    private Label noAgentPane;
    // ── Section list views ───────────────────────────────────────────────────
    @FXML
    private ListView<String> lvPositions;
    @FXML
    private ListView<String> lvIncomes;
    @FXML
    private ListView<String> lvAssets;
    @FXML
    private ListView<String> lvParticipations;
    @FXML
    private ListView<String> lvFamilyMembers;
    // ── Internal state ───────────────────────────────────────────────────────
    private SubmitDeclarationController ctrl;

    // ── Initialise ───────────────────────────────────────────────────────────

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        User user = SessionManager.getInstance().getCurrentUser();
        if (!(user instanceof PoliticalAgent)) {
            if (noAgentPane != null) {
                noAgentPane.setVisible(true);
                noAgentPane.setManaged(true);
            }
            return;
        }
        PoliticalAgent agent = (PoliticalAgent) user;
        Repositories repos = Repositories.getInstance();
        LocationService locationService = new LocationService(
                repos.getMunicipalityRepository(),
                repos.getParishRepository()
        );
        ctrl = new SubmitDeclarationController(
                repos.getInstitutionRepository(),
                repos.getFunctionRepository(),
                repos.getDeclarationOfInterestsRepository(),
                agent,
                locationService
        );

        cbMandate.setItems(FXCollections.observableArrayList(ctrl.getAgentMandates()));
        cbMandate.setConverter(new javafx.util.StringConverter<Mandate>() {
            @Override
            public String toString(Mandate m) {
                return m == null ? "" : m.toString();
            }

            @Override
            public Mandate fromString(String s) {
                return null;
            }
        });

        // Refresh available types whenever the mandate changes
        cbMandate.valueProperty().addListener((obs, old, m) -> refreshDeclarationTypes(m));

        if (!ctrl.getAgentMandates().isEmpty()) {
            cbMandate.getSelectionModel().selectFirst();
        }
        tfYear.setText(String.valueOf(LocalDate.now().getYear()));
    }

    /**
     * Refreshes the declaration type combo to hide INITIAL when already used.
     */
    private void refreshDeclarationTypes(Mandate mandate) {
        if (mandate == null || ctrl == null) return;
        List<DeclarationType> available = ctrl.getAvailableDeclarationTypes(mandate);
        cbDeclType.setItems(FXCollections.observableArrayList(available));
        cbDeclType.getSelectionModel().selectFirst();
    }

    // ── Import from previous declaration (AC2) ───────────────────────────────

    @FXML
    private void handleImportPrevious() {
        if (ctrl == null) return;
        Mandate mandate = cbMandate.getValue();
        if (mandate == null) {
            showError("Please select a mandate first.");
            return;
        }

        List<DeclarationOfInterests> previous = ctrl.getPreviousDeclarations(mandate);
        if (previous.isEmpty()) {
            showInfo("No previous declarations found for this mandate.");
            return;
        }

        List<String> options = new ArrayList<>();
        for (DeclarationOfInterests d : previous) {
            options.add("[" + d.getDeclarationType() + "] " + d.getSubmissionDate()
                    + " — " + d.getStatus());
        }

        ChoiceDialog<String> dlg = new ChoiceDialog<>(options.get(0), options);
        dlg.setTitle("Import Previous Declaration");
        dlg.setHeaderText("Select the declaration to import data from:");
        Optional<String> choice = dlg.showAndWait();
        if (choice.isEmpty()) return;

        int idx = options.indexOf(choice.get());
        ImportedItemsData imported = ctrl.importDeclarationData(previous.get(idx));

        // Pre-fill all lists from the imported data
        positions.clear();
        lvPositions.getItems().clear();
        incomes.clear();
        lvIncomes.getItems().clear();
        assets.clear();
        lvAssets.getItems().clear();
        participations.clear();
        lvParticipations.getItems().clear();
        familyMembers.clear();
        lvFamilyMembers.getItems().clear();

        imported.getPositions().forEach(p -> {
            positions.add(p);
            lvPositions.getItems().add(p.toString());
        });
        imported.getIncomes().forEach(i -> {
            incomes.add(i);
            lvIncomes.getItems().add(i.toString());
        });
        imported.getAssets().forEach(a -> {
            assets.add(a);
            lvAssets.getItems().add(a.toString());
        });
        imported.getParticipations().forEach(bp -> {
            participations.add(bp);
            lvParticipations.getItems().add(bp.toString());
        });
        imported.getFamilyMembers().forEach(fm -> {
            familyMembers.add(fm);
            lvFamilyMembers.getItems().add(fm.toString());
        });

        showInfo("Data imported. Review and add/remove items as needed.");
    }

    // ── Add Professional Position ────────────────────────────────────────────

    @FXML
    private void handleAddPosition() {
        List<Institution> institutions = ctrl.getInstitutions();
        List<Function> functions = ctrl.getFunctions();
        if (functions.isEmpty()) {
            showError("No functions registered (US05).");
            return;
        }
        if (institutions.isEmpty()) {
            showError("No institutions registered (US04).");
            return;
        }

        Dialog<ProfessionalPositionItem> dlg = new Dialog<>();
        dlg.setTitle("Add Professional Position");
        dlg.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        VBox c = new VBox(10);
        c.setStyle("-fx-padding: 16;");

        ComboBox<Institution> cbInst = new ComboBox<>(FXCollections.observableArrayList(institutions));
        cbInst.setConverter(instConverter());
        cbInst.getSelectionModel().selectFirst();

        ListView<Function> lvFnc = new ListView<>(FXCollections.observableArrayList(functions));
        lvFnc.setCellFactory(lv -> new ListCell<>() {
            @Override
            protected void updateItem(Function f, boolean e) {
                super.updateItem(f, e);
                setText(e || f == null ? "" : f.getName());
            }
        });
        lvFnc.getSelectionModel().setSelectionMode(SelectionMode.MULTIPLE);
        lvFnc.setPrefHeight(100);

        ComboBox<PositionType> cbPosType = new ComboBox<>(FXCollections.observableArrayList(PositionType.values()));
        cbPosType.getSelectionModel().selectFirst();

        DatePicker dpStart = new DatePicker(LocalDate.now());
        DatePicker dpEnd = new DatePicker();
        TextField tfPay = new TextField("0.00");

        c.getChildren().addAll(
                new Label("Institution:"), cbInst,
                new Label("Functions (Ctrl for multi-select):"), lvFnc,
                new Label("Position Type:"), cbPosType,
                new Label("Start Date:"), dpStart,
                new Label("End Date (blank = ongoing):"), dpEnd,
                new Label("Annual Gross Payment (EUR):"), tfPay);
        dlg.getDialogPane().setContent(c);

        dlg.setResultConverter(btn -> {
            if (btn != ButtonType.OK) return null;
            try {
                List<Function> sel = new ArrayList<>(lvFnc.getSelectionModel().getSelectedItems());
                if (sel.isEmpty()) sel.add(functions.get(0));
                double pay = Double.parseDouble(tfPay.getText().trim());
                return new ProfessionalPositionItem(cbPosType.getValue(), cbInst.getValue(),
                        sel, dpStart.getValue(), dpEnd.getValue(), new Money(pay, "EUR"));
            } catch (Exception e) {
                showError(e.getMessage());
                return null;
            }
        });

        dlg.showAndWait().ifPresent(item -> {
            positions.add(item);
            lvPositions.getItems().add(item.toString());
        });
    }

    // ── Add Income ───────────────────────────────────────────────────────────

    @FXML
    private void handleAddIncome() {
        List<Institution> institutions = ctrl.getInstitutions();

        Dialog<IncomeItem> dlg = new Dialog<>();
        dlg.setTitle("Add Income");
        dlg.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        VBox c = new VBox(10);
        c.setStyle("-fx-padding: 16;");

        TextField tfAmount = new TextField("0.00");
        TextField tfDesc = new TextField();
        ComboBox<IncomeSource> cbSrc = new ComboBox<>(FXCollections.observableArrayList(IncomeSource.values()));
        cbSrc.getSelectionModel().selectFirst();
        CheckBox cbHasInst = new CheckBox("Associate with institution");
        ComboBox<Institution> cbInst = new ComboBox<>(FXCollections.observableArrayList(institutions));
        cbInst.setConverter(instConverter());
        cbInst.setDisable(true);
        cbHasInst.selectedProperty().addListener((obs, old, val) -> cbInst.setDisable(!val));
        if (!institutions.isEmpty()) cbInst.getSelectionModel().selectFirst();

        DatePicker dpStart = new DatePicker(LocalDate.now());
        DatePicker dpEnd = new DatePicker();

        c.getChildren().addAll(
                new Label("Amount (EUR):"), tfAmount,
                new Label("Description:"), tfDesc,
                new Label("Source:"), cbSrc,
                cbHasInst, cbInst,
                new Label("Start Date:"), dpStart,
                new Label("End Date (blank = ongoing):"), dpEnd);
        dlg.getDialogPane().setContent(c);

        dlg.setResultConverter(btn -> {
            if (btn != ButtonType.OK) return null;
            try {
                double amount = Double.parseDouble(tfAmount.getText().trim());
                Institution inst = cbHasInst.isSelected() ? cbInst.getValue() : null;
                return new IncomeItem(new Money(amount, "EUR"), tfDesc.getText().trim(),
                        cbSrc.getValue(), inst, dpStart.getValue(), dpEnd.getValue());
            } catch (Exception e) {
                showError(e.getMessage());
                return null;
            }
        });

        dlg.showAndWait().ifPresent(item -> {
            incomes.add(item);
            lvIncomes.getItems().add(item.toString());
        });
    }

    // ── Add Asset ────────────────────────────────────────────────────────────

    @FXML
    private void handleAddAsset() {
        ChoiceDialog<String> typeDlg = new ChoiceDialog<>("Real Estate", "Real Estate", "Vehicle");
        typeDlg.setTitle("Asset Type");
        typeDlg.setHeaderText("Select asset type:");
        typeDlg.showAndWait().ifPresent(choice -> {
            if ("Real Estate".equals(choice)) addRealEstate();
            else addVehicle();
        });
    }

    private void addRealEstate() {
        Dialog<RealEstate> dlg = new Dialog<>();
        dlg.setTitle("Add Real Estate");
        dlg.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        VBox c = new VBox(10);
        c.setStyle("-fx-padding: 16;");

        TextField tfDesc = new TextField();
        ComboBox<AssetType> cbType = new ComboBox<>(FXCollections.observableArrayList(AssetType.values()));
        cbType.getSelectionModel().selectFirst();
        TextField tfAddress = new TextField();

        ComboBox<Municipality> cbMunic = new ComboBox<>();
        cbMunic.setMaxWidth(Double.MAX_VALUE);
        ComboBox<Parish> cbParish = new ComboBox<>();
        cbParish.setMaxWidth(Double.MAX_VALUE);

        MunicipalityParishPicker.setup(
                cbMunic, cbParish,
                Repositories.getInstance().getMunicipalityRepository(),
                Repositories.getInstance().getParishRepository());

        TextField tfValue = new TextField("0.00");
        DatePicker dpAcq = new DatePicker(LocalDate.now());

        c.getChildren().addAll(
                new Label("Description:"), tfDesc,
                new Label("Type:"), cbType,
                new Label("Address:"), tfAddress,
                new Label("Municipality:"), cbMunic,
                new Label("Parish (optional):"), cbParish,
                new Label("Estimated Value (EUR):"), tfValue,
                new Label("Acquisition Date:"), dpAcq);
        dlg.getDialogPane().setContent(c);

        LocationService locationService = new LocationService(
                Repositories.getInstance().getMunicipalityRepository(),
                Repositories.getInstance().getParishRepository());

        dlg.setResultConverter(btn -> {
            if (btn != ButtonType.OK) return null;
            try {
                double val = Double.parseDouble(tfValue.getText().trim());
                Municipality municipality = MunicipalityParishPicker.resolveMunicipality(cbMunic, locationService);
                if (municipality == null) { showError("Municipality is required."); return null; }
                Parish parish = MunicipalityParishPicker.resolveParish(cbParish, municipality, locationService);
                return new RealEstate(tfDesc.getText().trim(), cbType.getValue(),
                        tfAddress.getText().trim(), municipality,
                        parish, new Money(val, "EUR"), dpAcq.getValue());
            } catch (Exception e) { showError(e.getMessage()); return null; }
        });

        dlg.showAndWait().ifPresent(item -> {
            assets.add(item);
            lvAssets.getItems().add(item.toString());
        });
    }

    private void addVehicle() {
        Dialog<Vehicle> dlg = new Dialog<>();
        dlg.setTitle("Add Vehicle");
        dlg.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        VBox c = new VBox(10);
        c.setStyle("-fx-padding: 16;");
        TextField tfDesc = new TextField();
        ComboBox<VehicleType> cbType = new ComboBox<>(FXCollections.observableArrayList(VehicleType.values()));
        cbType.getSelectionModel().selectFirst();
        TextField tfPlate = new TextField();
        TextField tfValue = new TextField("0.00");
        DatePicker dpAcq = new DatePicker(LocalDate.now());

        c.getChildren().addAll(
                new Label("Description:"), tfDesc,
                new Label("Type:"), cbType,
                new Label("License Plate:"), tfPlate,
                new Label("Estimated Value (EUR):"), tfValue,
                new Label("Acquisition Date:"), dpAcq);
        dlg.getDialogPane().setContent(c);

        dlg.setResultConverter(btn -> {
            if (btn != ButtonType.OK) return null;
            try {
                double val = Double.parseDouble(tfValue.getText().trim());
                return new Vehicle(tfDesc.getText().trim(), cbType.getValue(),
                        tfPlate.getText().trim(), new Money(val, "EUR"), dpAcq.getValue());
            } catch (Exception e) {
                showError(e.getMessage());
                return null;
            }
        });

        dlg.showAndWait().ifPresent(item -> {
            assets.add(item);
            lvAssets.getItems().add(item.toString());
        });
    }

    // ── Add Business Participation ───────────────────────────────────────────

    @FXML
    private void handleAddParticipation() {
        List<Institution> companies = ctrl.getCompanies();
        if (companies.isEmpty()) {
            showError("No companies registered. Register a COMPANY institution first.");
            return;
        }

        Dialog<BusinessParticipationItem> dlg = new Dialog<>();
        dlg.setTitle("Add Business Participation");
        dlg.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        VBox c = new VBox(10);
        c.setStyle("-fx-padding: 16;");
        ComboBox<Institution> cbComp = new ComboBox<>(FXCollections.observableArrayList(companies));
        cbComp.setConverter(instConverter());
        cbComp.getSelectionModel().selectFirst();
        ComboBox<ParticipationType> cbPartType =
                new ComboBox<>(FXCollections.observableArrayList(ParticipationType.values()));
        cbPartType.getSelectionModel().selectFirst();
        TextField tfPct = new TextField();
        Label lblPct = new Label("Percentage (%) — required for QUOTA:");
        cbPartType.valueProperty().addListener((obs, old, val) ->
                tfPct.setDisable(val != ParticipationType.QUOTA));
        tfPct.setDisable(true);
        TextField tfCost = new TextField("0.00");
        TextField tfMktV = new TextField("0.00");

        c.getChildren().addAll(
                new Label("Company:"), cbComp,
                new Label("Participation Type:"), cbPartType,
                lblPct, tfPct,
                new Label("Acquisition Cost (EUR):"), tfCost,
                new Label("Market Value (EUR):"), tfMktV);
        dlg.getDialogPane().setContent(c);

        dlg.setResultConverter(btn -> {
            if (btn != ButtonType.OK) return null;
            try {
                double cost = Double.parseDouble(tfCost.getText().trim());
                double mktV = Double.parseDouble(tfMktV.getText().trim());
                Double pct = (cbPartType.getValue() == ParticipationType.QUOTA
                        && !tfPct.getText().trim().isEmpty())
                        ? Double.parseDouble(tfPct.getText().trim()) : null;
                return new BusinessParticipationItem(cbComp.getValue(), cbPartType.getValue(),
                        pct, new Money(cost, "EUR"), new Money(mktV, "EUR"));
            } catch (Exception e) {
                showError(e.getMessage());
                return null;
            }
        });

        dlg.showAndWait().ifPresent(item -> {
            participations.add(item);
            lvParticipations.getItems().add(item.toString());
        });
    }

    // ── Add Family Member (Household — AC1) ──────────────────────────────────

    @FXML
    private void handleAddFamilyMember() {
        Dialog<FamilyMember> dlg = new Dialog<>();
        dlg.setTitle("Add Family Member");
        dlg.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        VBox c = new VBox(10);
        c.setStyle("-fx-padding: 16;");
        TextField tfName = new TextField();
        DatePicker dpBirth = new DatePicker();
        ComboBox<FamilyRelationshipType> cbRel =
                new ComboBox<>(FXCollections.observableArrayList(FamilyRelationshipType.values()));
        cbRel.getSelectionModel().selectFirst();

        c.getChildren().addAll(
                new Label("Full Name:"), tfName,
                new Label("Birth Date:"), dpBirth,
                new Label("Relationship Type:"), cbRel);
        dlg.getDialogPane().setContent(c);

        dlg.setResultConverter(btn -> {
            if (btn != ButtonType.OK) return null;
            try {
                return new FamilyMember(tfName.getText().trim(), dpBirth.getValue(), cbRel.getValue());
            } catch (Exception e) {
                showError(e.getMessage());
                return null;
            }
        });

        dlg.showAndWait().ifPresent(item -> {
            familyMembers.add(item);
            lvFamilyMembers.getItems().add(item.toString());
        });
    }

    // ── Remove-selected handlers ─────────────────────────────────────────────

    @FXML
    private void handleRemovePosition() {
        removeSelected(lvPositions, positions);
    }

    @FXML
    private void handleRemoveIncome() {
        removeSelected(lvIncomes, incomes);
    }

    @FXML
    private void handleRemoveAsset() {
        removeSelected(lvAssets, assets);
    }

    @FXML
    private void handleRemoveParticipation() {
        removeSelected(lvParticipations, participations);
    }

    @FXML
    private void handleRemoveFamilyMember() {
        removeSelected(lvFamilyMembers, familyMembers);
    }

    /**
     * Removes the item currently selected in the section list view from both
     * the visual list and its backing model list (kept index-aligned).
     */
    private void removeSelected(ListView<String> listView, List<?> model) {
        int idx = listView.getSelectionModel().getSelectedIndex();
        if (idx < 0) {
            showInfo("Select an item in the list to remove it.");
            return;
        }
        model.remove(idx);
        listView.getItems().remove(idx);
    }

    // ── Clear handlers ───────────────────────────────────────────────────────

    @FXML
    private void handleClearPositions() {
        positions.clear();
        lvPositions.getItems().clear();
    }

    @FXML
    private void handleClearIncomes() {
        incomes.clear();
        lvIncomes.getItems().clear();
    }

    @FXML
    private void handleClearAssets() {
        assets.clear();
        lvAssets.getItems().clear();
    }

    @FXML
    private void handleClearParticipations() {
        participations.clear();
        lvParticipations.getItems().clear();
    }

    @FXML
    private void handleClearFamilyMembers() {
        familyMembers.clear();
        lvFamilyMembers.getItems().clear();
    }

    // ── Submit ───────────────────────────────────────────────────────────────

    @FXML
    private void handleSubmit() {
        if (ctrl == null) {
            showError("Access restricted to Political Agents.");
            return;
        }

        Mandate mandate = cbMandate.getValue();
        DeclarationType dtype = cbDeclType.getValue();
        if (mandate == null) {
            showError("Please select a mandate.");
            return;
        }
        if (dtype == null) {
            showError("Please select a declaration type.");
            return;
        }

        int year;
        try {
            year = Integer.parseInt(tfYear.getText().trim());
        } catch (NumberFormatException e) {
            showError("Reference year must be a number.");
            return;
        }

        try {
            ctrl.validateDeclarationType(mandate, dtype);
        } catch (Exception e) {
            showError("Validation error: " + e.getMessage());
            return;
        }

        DeclarationOfInterests decl = new DeclarationOfInterests();
        decl.setDeclarationType(dtype);
        decl.setReferenceYear(year);
        decl.setSubmissionDate(LocalDate.now().toString());

        try {
            DeclarationSummaryDTO summary = ctrl.prepareDeclarationSummary(
                    mandate, decl, null,
                    positions, incomes, assets, participations, familyMembers);

            Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
            confirm.setTitle("Confirm Submission");
            confirm.setHeaderText("Declaration Summary");
            confirm.setContentText(
                    "Type: " + summary.getDeclarationType() + "\n" +
                            "Year: " + summary.getReferenceYear() + "\n" +
                            "Positions: " + positions.size() + "\n" +
                            "Incomes: " + incomes.size() + "\n" +
                            "Assets: " + assets.size() + "\n" +
                            "Participations: " + participations.size() + "\n" +
                            "Family Members: " + familyMembers.size() + "\n\n" +
                            "Confirm submission?");

            Optional<ButtonType> res = confirm.showAndWait();
            if (res.isEmpty() || res.get() != ButtonType.OK) return;

            DeclarationSummaryDTO submitted = ctrl.confirmSubmission();
            showSuccess("Declaration submitted. Status: " + submitted.getStatus());
            clearAll();
        } catch (Exception e) {
            showError(e.getMessage());
        }
    }

    // ── Helpers ──────────────────────────────────────────────────────────────

    private void clearAll() {
        handleClearPositions();
        handleClearIncomes();
        handleClearAssets();
        handleClearParticipations();
        handleClearFamilyMembers();
        cbMandate.getSelectionModel().selectFirst();
        tfYear.setText(String.valueOf(LocalDate.now().getYear()));
    }

    private javafx.util.StringConverter<Institution> instConverter() {
        return new javafx.util.StringConverter<Institution>() {
            @Override
            public String toString(Institution i) {
                return i == null ? "" : i.getName();
            }

            @Override
            public Institution fromString(String s) {
                return null;
            }
        };
    }

    private void showError(String msg) {
        lblFeedback.setText(msg);
        lblFeedback.getStyleClass().removeAll("success-label", "info-label");
        lblFeedback.getStyleClass().add("error-label");
        lblFeedback.setVisible(true);
        lblFeedback.setManaged(true);
    }

    private void showSuccess(String msg) {
        lblFeedback.setText(msg);
        lblFeedback.getStyleClass().removeAll("error-label", "info-label");
        lblFeedback.getStyleClass().add("success-label");
        lblFeedback.setVisible(true);
        lblFeedback.setManaged(true);
    }

    private void showInfo(String msg) {
        lblFeedback.setText(msg);
        lblFeedback.getStyleClass().removeAll("error-label", "success-label");
        lblFeedback.getStyleClass().add("info-label");
        lblFeedback.setVisible(true);
        lblFeedback.setManaged(true);
    }
}