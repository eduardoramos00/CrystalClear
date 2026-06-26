package pt.ipp.isep.dei.controller;

import pt.ipp.isep.dei.domain.enums.InstitutionType;
import pt.ipp.isep.dei.domain.institution.Institution;
import pt.ipp.isep.dei.domain.institution.Municipality;
import pt.ipp.isep.dei.domain.institution.Parish;
import pt.ipp.isep.dei.repository.InstitutionRepository;
import pt.ipp.isep.dei.service.LocationService;
import pt.ipp.isep.dei.service.RegisterInstitutionService;

import java.util.Arrays;
import java.util.List;

/**
 * Controller for US04 — Register Institution.
 */
public class RegisterInstitutionController {

    private final RegisterInstitutionService service;
    private final LocationService locationService;

    /**
     * Convenience constructor that builds the underlying service from the
     * supplied repository.
     *
     * @param institutionRepository repository that will hold the new institution
     * @param locationService       service for resolving municipalities and parishes
     */
    public RegisterInstitutionController(InstitutionRepository institutionRepository,
                                         LocationService locationService) {
        if (locationService == null)
            throw new IllegalArgumentException("LocationService cannot be null.");
        this.service = new RegisterInstitutionService(institutionRepository);
        this.locationService = locationService;
    }

    /**
     * Constructor used for testing: allows injecting a pre-built service.
     *
     * @param service         the {@link RegisterInstitutionService} collaborator (not null)
     * @param locationService service for resolving municipalities and parishes
     */
    public RegisterInstitutionController(RegisterInstitutionService service,
                                         LocationService locationService) {
        if (service == null)
            throw new IllegalArgumentException("Service cannot be null.");
        if (locationService == null)
            throw new IllegalArgumentException("LocationService cannot be null.");
        this.service = service;
        this.locationService = locationService;
    }

    /**
     * @return the predefined list of institution types (AC1).
     */
    public List<InstitutionType> getInstitutionTypes() {
        return Arrays.asList(InstitutionType.values());
    }

    /**
     * Registers a new {@link Institution} with the given attributes.
     */
    public Institution register(String name,
                                InstitutionType type,
                                String taxRegistrationNumber,
                                String nature,
                                String address,
                                Municipality municipality,
                                Parish parish) {
        return service.register(name, type, taxRegistrationNumber, nature, address, municipality, parish);
    }

    /**
     * Finds an existing municipality by name or creates and saves a new one.
     *
     * @param name the municipality name
     * @return the resolved Municipality, or null if name is blank
     */
    public Municipality findOrCreateMunicipality(String name) {
        return locationService.findOrCreateMunicipality(name);
    }

    /**
     * Finds an existing parish by name within a municipality, or creates and saves a new one.
     *
     * @param name         the parish name
     * @param municipality the municipality it belongs to
     * @return the resolved Parish, or null if name is blank
     */
    public Parish findOrCreateParish(String name, Municipality municipality) {
        return locationService.findOrCreateParish(name, municipality);
    }
}