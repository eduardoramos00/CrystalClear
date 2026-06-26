package pt.ipp.isep.dei.service;

import pt.ipp.isep.dei.domain.enums.InstitutionType;
import pt.ipp.isep.dei.domain.institution.Institution;
import pt.ipp.isep.dei.domain.institution.Municipality;
import pt.ipp.isep.dei.domain.institution.Parish;
import pt.ipp.isep.dei.repository.InstitutionRepository;

/**
 * US04 — Register Institution.
 *
 * <p>Applies the acceptance criteria of US04:
 * <ul>
 *     <li>AC1: type is selected from {@link InstitutionType} (enforced by the
 *     enum at the parameter signature);</li>
 *     <li>AC2: name, tax registration number, type, nature and address are
 *     required; municipality is required (Domain Model:
 *     {@code Institution "0..*" --> "1" Municipality});
 *     parish is optional.</li>
 * </ul>
 *
 * <p>The service also rejects duplicate registrations by tax registration
 * number — the Q17 client clarification flags duplicate handling as a
 * technical concern, and the NIF is the natural unique key.
 */
public class RegisterInstitutionService {

    private final InstitutionRepository institutionRepository;

    /**
     * Creates the service.
     *
     * @param institutionRepository repository of institutions (not null)
     */
    public RegisterInstitutionService(InstitutionRepository institutionRepository) {
        if (institutionRepository == null) {
            throw new IllegalArgumentException("Institution repository cannot be null.");
        }
        this.institutionRepository = institutionRepository;
    }

    /**
     * Registers a new institution.
     *
     * @param name institution name
     * @param institutionType institution type (AC1)
     * @param taxRegistrationNumber NIF (AC2)
     * @param nature institution nature (AC2)
     * @param address institution address (AC2)
     * @param municipality municipality (required by domain model)
     * @param parish parish (optional)
     * @return the registered institution
     * @throws IllegalArgumentException when a required field is missing
     * @throws IllegalStateException when the NIF is already registered
     */
    public Institution register(String name,
                                InstitutionType institutionType,
                                String taxRegistrationNumber,
                                String nature,
                                String address,
                                Municipality municipality,
                                Parish parish) {
        if (name == null || name.isBlank())
            throw new IllegalArgumentException("Name is required.");
        if (institutionType == null)
            throw new IllegalArgumentException("Institution type is required.");
        if (taxRegistrationNumber == null || taxRegistrationNumber.isBlank())
            throw new IllegalArgumentException("Tax registration number is required.");
        if (nature == null || nature.isBlank())
            throw new IllegalArgumentException("Nature is required.");
        if (address == null || address.isBlank())
            throw new IllegalArgumentException("Address is required.");
        if (municipality == null)
            throw new IllegalArgumentException("Municipality is required.");

        if (institutionRepository.existsByTaxRegistrationNumber(taxRegistrationNumber)) {
            throw new IllegalStateException(
                    "An institution with tax registration number '" + taxRegistrationNumber.trim() + "' is already registered.");
        }

        Institution institution = new Institution(
                name.trim(), institutionType, taxRegistrationNumber,
                nature, address, municipality, parish);
        institutionRepository.save(institution);
        return institution;
    }
}
