package pt.ipp.isep.dei.domain.registration;

import pt.ipp.isep.dei.domain.enums.UserRole;

import java.io.Serial;
import java.io.Serializable;

/**
 * Represents a specific registration request for the Administrator role.
 */
public class AdministratorRegistrationRequest extends RegistrationRequest {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * Constructs a registration request for an Administrator.
     *
     * @param name     The applicant's full name.
     * @param email    The applicant's email address.
     * @param password The applicant's desired password.
     */
    public AdministratorRegistrationRequest(String name, String email, String password) {
        super(name, email, password, UserRole.ADMINISTRATOR);
    }
}