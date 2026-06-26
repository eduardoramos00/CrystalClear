package pt.ipp.isep.dei.ui.gui;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.chart.StackedBarChart;
import javafx.scene.chart.XYChart;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import pt.ipp.isep.dei.controller.AnalyseIncomeController;
import pt.ipp.isep.dei.domain.user.PoliticalAgent;
import pt.ipp.isep.dei.repository.Repositories;
import pt.ipp.isep.dei.service.IncomeEvolutionService;
import pt.ipp.isep.dei.service.IncomeEvolutionService.EvolutionPoint;

import java.net.URL;
import java.time.LocalDate;
import java.util.List;
import java.util.ResourceBundle;
import java.util.TreeSet;

public class AnalyseIncomeFXController implements Initializable {

    @FXML private ComboBox<PoliticalAgent> cbAgent;
    @FXML private DatePicker dpStart;
    @FXML private DatePicker dpEnd;

    @FXML private VBox resultCard;
    @FXML private Label lblAgentResult;
    @FXML private VBox emptyResult;
    @FXML private VBox dataBox;
    @FXML private Label lblWarning;

    @FXML private Label lblKpiDecls;
    @FXML private Label lblKpiLatest;
    @FXML private Label lblKpiLatestHint;
    @FXML private Label lblKpiVariation;
    @FXML private Label lblKpiVariationHint;

    @FXML private StackedBarChart<String, Number> chart;

    @FXML private TableView<EvolutionPoint> tblEvolution;
    @FXML private TableColumn<EvolutionPoint, String> colDate;
    @FXML private TableColumn<EvolutionPoint, String> colYear;
    @FXML private TableColumn<EvolutionPoint, String> colTotal;
    @FXML private TableColumn<EvolutionPoint, String> colAbsVar;
    @FXML private TableColumn<EvolutionPoint, String> colRelVar;

    private AnalyseIncomeController ctrl;

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        ctrl = new AnalyseIncomeController(
                Repositories.getInstance().getPoliticalAgentRepository(),
                new IncomeEvolutionService(Repositories.getInstance().getDeclarationOfInterestsRepository()));

        List<PoliticalAgent> agents = ctrl.getAvailablePoliticalAgents();
        cbAgent.setItems(FXCollections.observableArrayList(agents));
        cbAgent.setConverter(new javafx.util.StringConverter<PoliticalAgent>() {
            @Override public String toString(PoliticalAgent a)   { return a == null ? "" : a.getName(); }
            @Override public PoliticalAgent fromString(String s) { return null; }
        });
        if (!agents.isEmpty()) cbAgent.getSelectionModel().selectFirst();

        dpStart.setValue(LocalDate.now().minusYears(2));
        dpEnd.setValue(LocalDate.now());

        setupTableColumns();
    }

    @FXML
    private void handleAnalyse() {
        PoliticalAgent agent = cbAgent.getValue();
        LocalDate start = dpStart.getValue();
        LocalDate end   = dpEnd.getValue();

        if (agent == null) { showError("Please select a political agent."); return; }
        if (start == null) { showError("Please select a start date."); return; }
        if (end   == null) { showError("Please select an end date."); return; }
        if (start.isAfter(end)) { showError("Start date must be before or equal to end date."); return; }

        try {
            List<EvolutionPoint> points = ctrl.getIncomeEvolutionData(agent, start, end);
            lblAgentResult.setText(agent.getName() + "  |  " + start + " → " + end);

            boolean hasData = !points.isEmpty();
            setVisible(emptyResult, !hasData);
            setVisible(dataBox, hasData);
            if (hasData) {
                setVisible(lblWarning, points.size() == 1);
                fillKpis(points);
                fillChart(points);
                tblEvolution.setItems(FXCollections.observableArrayList(points));
            }

            setVisible(resultCard, true);
        } catch (Exception e) {
            showError(e.getMessage());
        }
    }

    @FXML
    private void handleClear() {
        cbAgent.getSelectionModel().clearSelection();
        dpStart.setValue(LocalDate.now().minusYears(2));
        dpEnd.setValue(LocalDate.now());
        setVisible(resultCard, false);
    }

    private void fillKpis(List<EvolutionPoint> points) {
        EvolutionPoint first = points.get(0);
        EvolutionPoint last  = points.get(points.size() - 1);

        lblKpiDecls.setText(String.valueOf(points.size()));
        lblKpiLatest.setText(eur(last.getTotal()));
        lblKpiLatestHint.setText("declared on " + last.getSubmissionDate());

        if (points.size() < 2) {
            lblKpiVariation.setText("—");
            lblKpiVariationHint.setText("needs at least 2 declarations");
            setVariationColor(null);
            return;
        }

        double absolute = last.getTotal() - first.getTotal();
        String text = String.format("%+,.2f EUR", absolute);
        if (first.getTotal() != 0) {
            text += String.format(" (%+.1f%%)", absolute / first.getTotal() * 100.0);
        }
        lblKpiVariation.setText(text);
        lblKpiVariationHint.setText("first vs. last declaration");
        setVariationColor(absolute);
    }

    private void setVariationColor(Double absolute) {
        lblKpiVariation.getStyleClass().removeAll(
                "metric-value-green", "metric-value-red", "metric-value-slate");
        if (absolute == null || absolute == 0) {
            lblKpiVariation.getStyleClass().add("metric-value-slate");
        } else {
            lblKpiVariation.getStyleClass().add(absolute > 0 ? "metric-value-green" : "metric-value-red");
        }
    }

    private void fillChart(List<EvolutionPoint> points) {
        chart.getData().clear();

        // Stable category labels, unique even if two declarations share a date
        String[] categories = new String[points.size()];
        for (int i = 0; i < points.size(); i++) {
            EvolutionPoint p = points.get(i);
            categories[i] = p.getSubmissionDate() + "\n(ref. " + p.getReferenceYear() + ")";
        }

        // One stacked series per income source found in the period
        TreeSet<String> sources = new TreeSet<>();
        for (EvolutionPoint p : points) sources.addAll(p.getBreakdown().keySet());

        for (String source : sources) {
            XYChart.Series<String, Number> series = new XYChart.Series<>();
            series.setName(source);
            for (int i = 0; i < points.size(); i++) {
                double value = points.get(i).getBreakdown().getOrDefault(source, 0.0);
                series.getData().add(new XYChart.Data<>(categories[i], value));
            }
            chart.getData().add(series);
        }
    }

    private void setupTableColumns() {
        colDate.setCellValueFactory(cd -> new SimpleStringProperty(
                String.valueOf(cd.getValue().getSubmissionDate())));
        colYear.setCellValueFactory(cd -> new SimpleStringProperty(
                String.valueOf(cd.getValue().getReferenceYear())));
        colTotal.setCellValueFactory(cd -> new SimpleStringProperty(
                eur(cd.getValue().getTotal())));
        colAbsVar.setCellValueFactory(cd -> {
            Double v = cd.getValue().getAbsoluteVariation();
            return new SimpleStringProperty(v == null ? "—" : String.format("%+,.2f EUR", v));
        });
        colRelVar.setCellValueFactory(cd -> {
            Double v = cd.getValue().getRelativeVariation();
            return new SimpleStringProperty(v == null ? "—" : String.format("%+.2f%%", v));
        });
    }

    private String eur(double value) {
        return String.format("%,.2f EUR", value);
    }

    private void setVisible(javafx.scene.Node node, boolean visible) {
        node.setManaged(visible);
        node.setVisible(visible);
    }

    private void showError(String msg) { ToastManager.show(cbAgent, msg, ToastManager.Type.ERROR); }
}
