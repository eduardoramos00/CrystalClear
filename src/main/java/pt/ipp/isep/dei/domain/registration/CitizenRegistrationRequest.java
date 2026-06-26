package pt.ipp.isep.dei.domain.registration;

import pt.ipp.isep.dei.domain.enums.UserRole;
import pt.ipp.isep.dei.domain.utils.NifValidator;

import java.io.Serial;

/**
 * Represents a specific registration request for the Citizen role.
 * Includes the mandatory National ID number validation.
 */
public class CitizenRegistrationRequest extends RegistrationRequest {

    @Serial
    private static final long serialVersionUID = 1L;

    private final String nationalIdNumber;

    /**
     * Constructs a registration request for a Citizen.
     *
     * @param name             The applicant's full name.
     * @param email            The applicant's email address.
     * @param password         The applicant's desired password.
     * @param nationalIdNumber The citizen's national identification number.
     * @throws IllegalArgumentException If the national ID number is null or blank.
     */
    public CitizenRegistrationRequest(String name, String email, String password, String nationalIdNumber) {
        super(name, email, password, UserRole.CITIZEN);
        if (nationalIdNumber == null || nationalIdNumber.isBlank())
            throw new IllegalArgumentException("National ID number must not be null or blank.");
        NifValidator.validate(nationalIdNumber);
        this.nationalIdNumber = nationalIdNumber;
    }

    /**
     * Retrieves the applicant's national ID number.
     *
     * @return The national ID number.
     */
    public String getNationalIdNumber() {
        return nationalIdNumber;
    }
}