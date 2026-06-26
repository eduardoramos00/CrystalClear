package pt.ipp.isep.dei.domain.registration;

import pt.ipp.isep.dei.domain.enums.UserRole;

import java.io.Serial;

/**
 * Represents a specific registration request for the Journalist role.
 * Includes the mandatory professional press card number verification.
 */
public class JournalistRegistrationRequest extends RegistrationRequest {

    @Serial
    private static final long serialVersionUID = 1L;

    private final String pressCardNumber;

    /**
     * Constructs a registration request for a Journalist.
     *
     * @param name            The applicant's full name.
     * @param email           The applicant's email address.
     * @param password        The applicant's desired password.
     * @param pressCardNumber The journalist's professional press card number.
     * @throws IllegalArgumentException If the press card number is null or blank.
     */
    public JournalistRegistrationRequest(String name, String email, String password, String pressCardNumber) {
        super(name, email, password, UserRole.JOURNALIST);
        if (pressCardNumber == null || pressCardNumber.isBlank())
            throw new IllegalArgumentException("Press card number must not be null or blank.");
        this.pressCardNumber = pressCardNumber;
    }

    /**
     * Retrieves the applicant's professional press card number.
     *
     * @return The press card number.
     */
    public String getPressCardNumber() {
        return pressCardNumber;
    }
}