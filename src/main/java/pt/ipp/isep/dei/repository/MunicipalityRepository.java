package pt.ipp.isep.dei.repository;

import pt.ipp.isep.dei.domain.institution.Municipality;

import java.io.Serial;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

public class MunicipalityRepository implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private final List<Municipality> municipalities = new ArrayList<>();

    /**
     * Saves a municipality if one with the same name does not already exist.
     *
     * @param municipality the municipality to save
     * @return true if saved, false if duplicate
     */
    public boolean save(Municipality municipality) {
        if (municipality == null || findByName(municipality.getName()).isPresent())
            return false;
        return municipalities.add(municipality);
    }

    /**
     * Returns all registered municipalities.
     *
     * @return unmodifiable list of municipalities
     */
    public List<Municipality> findAll() {
        return Collections.unmodifiableList(municipalities);
    }

    /**
     * Finds a municipality by its exact name (case-insensitive).
     *
     * @param name the municipality name
     * @return an Optional containing the municipality, or empty if not found
     */
    public Optional<Municipality> findByName(String name) {
        if (name == null || name.isBlank()) return Optional.empty();
        return municipalities.stream()
                .filter(m -> m.getName().equalsIgnoreCase(name.trim()))
                .findFirst();
    }
}