package pt.ipp.isep.dei.domain.institution;

import pt.ipp.isep.dei.domain.enums.InstitutionType;

import java.io.Serial;
import java.io.Serializable;

/**
 * Represents an institution (e.g., Company, Political Party, Foundation,
 * Institute, Association).
 * <p>
 * The minimal attributes for an institution were introduced together with
 * registration features in earlier user stories. US04 (Register Institution)
 * extends the entity with {@code nature}, {@code address}, {@code municipality}
 * and {@code parish}; AC2 of US04 lists name, tax registration number, type,
 * nature and address as identifying data, while municipality is required and
 * parish optional.
 * </p>
 */
public class Institution implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private String name;
    private InstitutionType institutionType;
    private String taxRegistrationNumber;
    private String nature;
    private String address;
    private Municipality municipality;
    private Parish parish;

    /**
     * Constructs an institution without a tax registration number.
     *
     * @param name            The institution name.
     * @param institutionType The institution type.
     * @throws IllegalArgumentException If the name is blank or the type is null.
     */
    public Institution(String name, InstitutionType institutionType) {
        setName(name);
        setInstitutionType(institutionType);
    }

    /**
     * Constructs an institution including its tax registration number (NIF),
     * required by US25 to populate the {@code company_NIF} column of the
     * Holdings dataset.
     *
     * @param name                  The institution name.
     * @param institutionType       The institution type.
     * @param taxRegistrationNumber The NIF (may be null or blank for non-companies).
     * @throws IllegalArgumentException If the name is blank or the type is null.
     */
    public Institution(String name, InstitutionType institutionType, String taxRegistrationNumber) {
        setName(name);
        setInstitutionType(institutionType);
        setTaxRegistrationNumber(taxRegistrationNumber);
    }

    /**
     * Full constructor for US04 (Register Institution). All fields listed in
     * AC2 are required; municipality is required because the domain model
     * states {@code Institution "0..*" --> "1" Municipality}; parish remains
     * optional.
     *
     * @param name                  The institution name.
     * @param institutionType       The institution type.
     * @param taxRegistrationNumber The NIF.
     * @param nature                The institution nature (descriptive).
     * @param address               The institution address.
     * @param municipality          The municipality where it is located.
     * @param parish                The parish (optional, may be null).
     * @throws IllegalArgumentException If mandatory fields (name, type) are invalid.
     */
    public Institution(String name,
                       InstitutionType institutionType,
                       String taxRegistrationNumber,
                       String nature,
                       String address,
                       Municipality municipality,
                       Parish parish) {
        setName(name);
        setInstitutionType(institutionType);
        setTaxRegistrationNumber(taxRegistrationNumber);
        setNature(nature);
        setAddress(address);
        setMunicipality(municipality);
        setParish(parish);
    }

    /**
     * Retrieves the tax registration number.
     * * @return The NIF, or {@code null} if it was not set.
     */
    public String getTaxRegistrationNumber() {
        return taxRegistrationNumber;
    }

    /**
     * Sets the tax registration number. Null and blank values are normalized to {@code null}.
     * * @param taxRegistrationNumber The NIF to set.
     */
    public void setTaxRegistrationNumber(String taxRegistrationNumber) {
        this.taxRegistrationNumber = (taxRegistrationNumber == null || taxRegistrationNumber.isBlank())
                ? null : taxRegistrationNumber.trim();
    }

    /**
     * Retrieves the institution name.
     *
     * @return The institution name.
     */
    public String getName() {
        return name;
    }

    /**
     * Sets the institution name.
     *
     * @param name The institution name.
     * @throws IllegalArgumentException If the name is null or empty.
     */
    public void setName(String name) {
        if (name == null || name.isEmpty()) {
            throw new IllegalArgumentException("The institution's name cannot be left blank.");
        }
        this.name = name;
    }

    /**
     * Retrieves the institution type.
     *
     * @return The institution type.
     */
    public InstitutionType getInstitutionType() {
        return institutionType;
    }

    /**
     * Sets the institution type.
     *
     * @param institutionType The institution type.
     * @throws IllegalArgumentException If the type is null.
     */
    public void setInstitutionType(InstitutionType institutionType) {
        if (institutionType == null) {
            throw new IllegalArgumentException("The institution type cannot be null.");
        }
        this.institutionType = institutionType;
    }

    /**
     * Retrieves the institution nature (descriptive field).
     *
     * @return The institution nature, or {@code null} if not set.
     */
    public String getNature() {
        return nature;
    }

    /**
     * Sets the institution nature. Blank values are normalized to {@code null};
     * non-blank values are trimmed.
     *
     * @param nature The institution nature.
     */
    public void setNature(String nature) {
        this.nature = (nature == null || nature.isBlank()) ? null : nature.trim();
    }

    /**
     * Retrieves the institution address.
     *
     * @return The institution address, or {@code null} if not set.
     */
    public String getAddress() {
        return address;
    }

    /**
     * Sets the institution address. Blank values are normalized to {@code null};
     * non-blank values are trimmed.
     *
     * @param address The institution address.
     */
    public void setAddress(String address) {
        this.address = (address == null || address.isBlank()) ? null : address.trim();
    }

    /**
     * Retrieves the municipality where the institution is located.
     *
     * @return The municipality, or {@code null} if not set.
     */
    public Municipality getMunicipality() {
        return municipality;
    }

    /**
     * Sets the municipality for the institution.
     *
     * @param municipality The municipality.
     */
    public void setMunicipality(Municipality municipality) {
        this.municipality = municipality;
    }

    /**
     * Retrieves the parish where the institution is located.
     *
     * @return The parish, or {@code null} if not set.
     */
    public Parish getParish() {
        return parish;
    }

    /**
     * Sets the parish for the institution (optional).
     *
     * @param parish The parish.
     */
    public void setParish(Parish parish) {
        this.parish = parish;
    }

    /**
     * Returns a textual representation of the institution.
     *
     * @return A string containing the name and type.
     */
    @Override
    public String toString() {
        return name + " [" + institutionType + "]";
    }
}