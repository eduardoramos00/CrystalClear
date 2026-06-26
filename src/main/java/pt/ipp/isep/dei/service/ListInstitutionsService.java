package pt.ipp.isep.dei.service;

import pt.ipp.isep.dei.domain.enums.InstitutionType;
import pt.ipp.isep.dei.domain.institution.Institution;
import pt.ipp.isep.dei.repository.InstitutionRepository;

import java.util.List;
import java.util.Map;

/**
 * US03 — List Institutions.
 *
 * <p>AC1: institutions are grouped by type and listed alphabetically by name
 * within each group. The grouping itself is delegated to the repository so it
 * stays consistent across callers.
 */
public class ListInstitutionsService {

    private final InstitutionRepository institutionRepository;

    /**
     * Creates the service.
     *
     * @param institutionRepository repository of institutions (not null)
     */
    public ListInstitutionsService(InstitutionRepository institutionRepository) {
        if (institutionRepository == null) {
            throw new IllegalArgumentException("Institution repository cannot be null.");
        }
        this.institutionRepository = institutionRepository;
    }

    /**
     * @return institutions grouped by type and sorted alphabetically within
     * each type. Empty groups are omitted.
     */
    public Map<InstitutionType, List<Institution>> listGroupedByTypeSorted() {
        return institutionRepository.findAllGroupedByTypeSorted();
    }
}
