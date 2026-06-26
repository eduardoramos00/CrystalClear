package pt.ipp.isep.dei.ui.gui;

import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.scene.control.ComboBox;
import javafx.util.StringConverter;
import pt.ipp.isep.dei.domain.institution.Municipality;
import pt.ipp.isep.dei.domain.institution.Parish;
import pt.ipp.isep.dei.repository.MunicipalityRepository;
import pt.ipp.isep.dei.repository.ParishRepository;
import pt.ipp.isep.dei.service.LocationService;

import java.util.List;
import java.util.Locale;

public final class MunicipalityParishPicker {

    private MunicipalityParishPicker() {}

    public static void setup(
            ComboBox<Municipality> cbMunicipality,
            ComboBox<Parish>       cbParish,
            MunicipalityRepository municipalityRepo,
            ParishRepository       parishRepo) {

        // ── Municipality source ───────────────────────────────────────────────
        ObservableList<Municipality> municipalitySource =
                FXCollections.observableArrayList(municipalityRepo.findAll());
        FilteredList<Municipality> filteredMunic = new FilteredList<>(municipalitySource);

        cbMunicipality.setItems(filteredMunic);
        cbMunicipality.setEditable(true);
        cbMunicipality.setPromptText("Search or type municipality…");

        // KEY FIX: fromString() must return the real object, otherwise pressing Enter
        // commits null → value resets to null → editor clears → parishes never populate.
        cbMunicipality.setConverter(new StringConverter<Municipality>() {
            @Override public String toString(Municipality m) { return m == null ? "" : m.getName(); }
            @Override public Municipality fromString(String s) {
                if (s == null || s.isBlank()) return null;
                String q = s.trim();
                // Exact match first (case-insensitive), then first partial match in filtered list
                return filteredMunic.stream()
                        .filter(m -> m.getName().equalsIgnoreCase(q))
                        .findFirst()
                        .orElseGet(() -> filteredMunic.stream()
                                .filter(m -> m.getName().toLowerCase(Locale.ROOT)
                                              .contains(q.toLowerCase(Locale.ROOT)))
                                .findFirst()
                                .orElseGet(() -> municipalityRepo.findByName(q).orElse(null)));
            }
        });

        // ── Parish source (single list, reused; listener registered once) ─────
        ObservableList<Parish> parishSource = FXCollections.observableArrayList();
        FilteredList<Parish> filteredParish = new FilteredList<>(parishSource);

        cbParish.setItems(filteredParish);
        cbParish.setDisable(true);
        cbParish.setEditable(true);
        cbParish.setPromptText("Select municipality first…");

        // Same fix for parish converter
        cbParish.setConverter(new StringConverter<Parish>() {
            @Override public String toString(Parish p) { return p == null ? "" : p.getName(); }
            @Override public Parish fromString(String s) {
                if (s == null || s.isBlank()) return null;
                String q = s.trim();
                return filteredParish.stream()
                        .filter(p -> p.getName().equalsIgnoreCase(q))
                        .findFirst()
                        .orElseGet(() -> filteredParish.stream()
                                .filter(p -> p.getName().toLowerCase(Locale.ROOT)
                                              .contains(q.toLowerCase(Locale.ROOT)))
                                .findFirst()
                                .orElse(null));
            }
        });

        // Shared guard — true while we're doing programmatic changes
        boolean[] adjusting = {false};

        // ── Municipality text → defer predicate (JavaFX 21 cursor crash fix) ──
        cbMunicipality.getEditor().textProperty().addListener((obs, old, text) -> {
            if (adjusting[0]) return;
            Municipality sel = cbMunicipality.getSelectionModel().getSelectedItem();
            if (sel != null && sel.getName().equals(text)) return;
            final String q = text == null ? "" : text.toLowerCase(Locale.ROOT);
            Platform.runLater(() -> {
                if (adjusting[0]) return;
                filteredMunic.setPredicate(
                        m -> q.isEmpty() || m.getName().toLowerCase(Locale.ROOT).contains(q));
                if (!filteredMunic.isEmpty()) cbMunicipality.show();
            });
        });

        // ── Parish text → same deferred pattern ──────────────────────────────
        cbParish.getEditor().textProperty().addListener((obs, old, text) -> {
            if (adjusting[0]) return;
            Parish sel = cbParish.getSelectionModel().getSelectedItem();
            if (sel != null && sel.getName().equals(text)) return;
            final String q = text == null ? "" : text.toLowerCase(Locale.ROOT);
            Platform.runLater(() -> {
                if (adjusting[0]) return;
                filteredParish.setPredicate(
                        p -> q.isEmpty() || p.getName().toLowerCase(Locale.ROOT).contains(q));
                if (!filteredParish.isEmpty()) cbParish.show();
            });
        });

        // ── Municipality value → populate parishes ────────────────────────────
        cbMunicipality.valueProperty().addListener((obs, old, municipality) -> {
            adjusting[0] = true;
            cbParish.getSelectionModel().clearSelection();
            cbParish.getEditor().clear();
            filteredParish.setPredicate(null);
            Platform.runLater(() -> adjusting[0] = false);

            if (municipality == null) {
                parishSource.clear();
                cbParish.setDisable(true);
                cbParish.setPromptText("Select municipality first…");
                return;
            }

            List<Parish> parishes = parishRepo.findByMunicipality(municipality);
            parishSource.setAll(parishes);
            cbParish.setDisable(false);
            cbParish.setPromptText(parishes.isEmpty() ? "Type new parish name…" : "Search or type parish…");
        });

        // ── Parish value → guard text listener during commit ─────────────────
        cbParish.valueProperty().addListener((obs, old, parish) -> {
            if (parish == null) return;
            adjusting[0] = true;
            Platform.runLater(() -> adjusting[0] = false);
        });
    }

    public static void reset(ComboBox<Municipality> cbMunicipality,
                             ComboBox<Parish> cbParish) {
        cbMunicipality.getSelectionModel().clearSelection();
        cbMunicipality.getEditor().clear();
        cbParish.getSelectionModel().clearSelection();
        cbParish.getEditor().clear();
        cbParish.setDisable(true);
        cbParish.setPromptText("Select municipality first…");
    }

    public static Municipality resolveMunicipality(ComboBox<Municipality> cb,
                                                   LocationService locationService) {
        Municipality sel = cb.getSelectionModel().getSelectedItem();
        if (sel != null) return sel;
        String text = cb.getEditor().getText();
        if (text == null || text.isBlank()) return null;
        return locationService.findOrCreateMunicipality(text.trim());
    }

    public static Parish resolveParish(ComboBox<Parish> cb,
                                       Municipality municipality,
                                       LocationService locationService) {
        Parish sel = cb.getSelectionModel().getSelectedItem();
        if (sel != null) return sel;
        String text = cb.getEditor().getText();
        if (text == null || text.isBlank()) return null;
        return locationService.findOrCreateParish(text.trim(), municipality);
    }
}
