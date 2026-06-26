package pt.ipp.isep.dei.service;

import pt.ipp.isep.dei.domain.institution.Municipality;
import pt.ipp.isep.dei.domain.institution.Parish;
import pt.ipp.isep.dei.repository.MunicipalityRepository;
import pt.ipp.isep.dei.repository.ParishRepository;

/**
 * Centralizes the find-or-create logic for Municipality and Parish,
 * avoiding duplication across controllers that need to resolve locations.
 */
public class LocationService {

    private final MunicipalityRepository municipalityRepository;
    private final ParishRepository parishRepository;

    /**
     * Constructs the LocationService with the required repositories.
     *
     * @param municipalityRepository the municipality repository
     * @param parishRepository       the parish repository
     */
    public LocationService(MunicipalityRepository municipalityRepository,
                           ParishRepository parishRepository) {
        if (municipalityRepository == null)
            throw new IllegalArgumentException("Municipality repository cannot be null.");
        if (parishRepository == null)
            throw new IllegalArgumentException("Parish repository cannot be null.");
        this.municipalityRepository = municipalityRepository;
        this.parishRepository = parishRepository;
    }

    /**
     * Returns an existing municipality with the given name, or creates and
     * saves a new one if none exists.
     *
     * @param name the municipality name
     * @return the resolved Municipality, or null if name is blank
     */
    public Municipality findOrCreateMunicipality(String name) {
        if (name == null || name.isBlank()) return null;
        return municipalityRepository.findByName(name).orElseGet(() -> {
            Municipality m = new Municipality(name.trim());
            municipalityRepository.save(m);
            return m;
        });
    }

    /**
     * Returns an existing parish with the given name in the given municipality,
     * or creates and saves a new one if none exists.
     * Returns null if name is blank or municipality is null.
     *
     * @param name         the parish name
     * @param municipality the municipality the parish belongs to
     * @return the resolved Parish, or null if name is blank or municipality is null
     */
    public Parish findOrCreateParish(String name, Municipality municipality) {
        if (name == null || name.isBlank() || municipality == null) return null;
        return parishRepository.findByNameAndMunicipality(name, municipality).orElseGet(() -> {
            Parish p = new Parish(name.trim(), municipality);
            municipality.addParish(p);
            parishRepository.save(p);
            return p;
        });
    }
}