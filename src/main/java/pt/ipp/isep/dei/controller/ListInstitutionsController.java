package pt.ipp.isep.dei.controller;

import pt.ipp.isep.dei.domain.enums.InstitutionType;
import pt.ipp.isep.dei.domain.institution.Institution;
import pt.ipp.isep.dei.repository.InstitutionRepository;
import pt.ipp.isep.dei.service.ListInstitutionsService;

import java.util.List;
import java.util.Map;

/**
 * Controller for US03 — List Institutions.
 */
public class ListInstitutionsController {

    private final ListInstitutionsService service;

    /**
     * Convenience constructor that builds the underlying service from the
     * supplied repository.
     *
     * @param institutionRepository repository of institutions
     */
    public ListInstitutionsController(InstitutionRepository institutionRepository) {
        this.service = new ListInstitutionsService(institutionRepository);
    }

    /**
     * Constructor used for testing: allows injecting a pre-built service.
     *
     * @param service the {@link ListInstitutionsService} collaborator (not null)
     */
    public ListInstitutionsController(ListInstitutionsService service) {
        if (service == null) {
            throw new IllegalArgumentException("Service cannot be null.");
        }
        this.service = service;
    }

    /**
     * @return institutions grouped by type and alphabetically sorted within
     * each group (US03 AC1). Returns an empty map when no institutions are
     * registered (handled by the UI as the "no institutions" alt branch of the
     * SSD).
     */
    public Map<InstitutionType, List<Institution>> listGroupedByTypeSorted() {
        return service.listGroupedByTypeSorted();
    }
}
