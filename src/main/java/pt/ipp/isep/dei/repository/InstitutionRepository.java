package pt.ipp.isep.dei.repository;

import pt.ipp.isep.dei.domain.enums.InstitutionType;
import pt.ipp.isep.dei.domain.institution.Institution;

import java.io.Serial;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Repository for managing institutions.
 */
public class InstitutionRepository implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private List<Institution> institutionList = new ArrayList<Institution>();

    /**
     * Gets all institutions.
     *
     * @return list of institutions
     */
    public List<Institution> findAll() {
        return institutionList;
    }

    /**
     * Finds institutions by type.
     *
     * @param type institution type
     * @return list of institutions with the given type
     */
    public List<Institution> findByType(InstitutionType type) {
        if (type == null) {
            throw new IllegalArgumentException("The type cannot be null.");
        }
        List<Institution> resultado = new ArrayList<Institution>();
        for (int i = 0; i < institutionList.size(); i++) {
            if (institutionList.get(i).getInstitutionType() == type) {
                resultado.add(institutionList.get(i));
            }
        }
        return resultado;
    }

    /**
     * Finds an institution by its tax registration number (case-insensitive, trimmed).
     *
     * @param taxRegistrationNumber NIF to look up
     * @return matching institution, or {@code null} if none
     */
    public Institution findByTaxRegistrationNumber(String taxRegistrationNumber) {
        if (taxRegistrationNumber == null || taxRegistrationNumber.isBlank()) {
            return null;
        }
        String normalised = taxRegistrationNumber.trim();
        for (Institution candidate : institutionList) {
            if (candidate.getTaxRegistrationNumber() != null
                    && candidate.getTaxRegistrationNumber().equalsIgnoreCase(normalised)) {
                return candidate;
            }
        }
        return null;
    }

    /**
     * Tells whether an institution with the given NIF is already registered.
     *
     * @param taxRegistrationNumber NIF to look up
     * @return {@code true} if an institution with the given NIF exists
     */
    public boolean existsByTaxRegistrationNumber(String taxRegistrationNumber) {
        return findByTaxRegistrationNumber(taxRegistrationNumber) != null;
    }

    /**
     * Returns the institutions grouped by type and, within each group, sorted
     * alphabetically (case-insensitive) by name. Used by US03 (AC1). Empty
     * groups are omitted from the result. The map preserves the natural order
     * of {@link InstitutionType}.
     *
     * @return institutions grouped by type and alphabetically sorted
     */
    public Map<InstitutionType, List<Institution>> findAllGroupedByTypeSorted() {
        Map<InstitutionType, List<Institution>> grouped = new LinkedHashMap<>();
        for (InstitutionType type : InstitutionType.values()) {
            List<Institution> bucket = findByType(type);
            if (bucket.isEmpty()) continue;
            bucket.sort(Comparator.comparing(Institution::getName, String.CASE_INSENSITIVE_ORDER));
            grouped.put(type, bucket);
        }
        return grouped;
    }

    /**
     * Saves an institution.
     *
     * @param institution institution to save
     */
    public void save(Institution institution) {
        if (institution == null) {
            throw new IllegalArgumentException("The institution cannot be null.");
        }
        institutionList.add(institution);
    }
}
