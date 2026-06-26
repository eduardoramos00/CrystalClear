package pt.ipp.isep.dei.repository;

import pt.ipp.isep.dei.domain.institution.Municipality;
import pt.ipp.isep.dei.domain.institution.Parish;

import java.io.Serial;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

public class ParishRepository implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private final List<Parish> parishes = new ArrayList<>();

    /**
     * Saves a parish if one with the same name does not already exist.
     *
     * @param parish the parish to save
     * @return true if saved, false if duplicate
     */
    public boolean save(Parish parish) {
        if (parish == null) return false;
        if (findByNameAndMunicipality(parish.getName(), parish.getMunicipality()).isPresent())
            return false;
        return parishes.add(parish);
    }

    /**
     * Returns all registered parishes.
     *
     * @return unmodifiable list of parishes
     */
    public List<Parish> findAll() {
        return Collections.unmodifiableList(parishes);
    }

    /**
     * Finds a parish by its exact name (case-insensitive).
     *
     * @param name the parish name
     * @return an Optional containing the parish, or empty if not found
     */
    public Optional<Parish> findByName(String name) {
        if (name == null || name.isBlank()) return Optional.empty();
        return parishes.stream()
                .filter(p -> p.getName().equalsIgnoreCase(name.trim()))
                .findFirst();
    }

    /**
     * Finds a parish by name within a specific municipality.
     */
    public Optional<Parish> findByNameAndMunicipality(String name, Municipality municipality) {
        if (name == null || name.isBlank() || municipality == null) return Optional.empty();
        return parishes.stream()
                .filter(p -> p.getName().equalsIgnoreCase(name.trim())
                        && p.getMunicipality().equals(municipality))
                .findFirst();
    }

    /**
     * Returns all parishes belonging to a given municipality (BR22).
     *
     * @param municipality the municipality to filter by
     * @return list of parishes in that municipality
     */
    public List<Parish> findByMunicipality(Municipality municipality) {
        if (municipality == null) return Collections.emptyList();
        return parishes.stream()
                .filter(p -> municipality.equals(p.getMunicipality()))
                .collect(Collectors.toList());
    }
}