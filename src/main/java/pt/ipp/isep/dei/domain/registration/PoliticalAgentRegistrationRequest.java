package pt.ipp.isep.dei.domain.registration;

import pt.ipp.isep.dei.domain.enums.PoliticalRole;
import pt.ipp.isep.dei.domain.utils.NifValidator;
import pt.ipp.isep.dei.domain.enums.UserRole;
import pt.ipp.isep.dei.domain.institution.Institution;

import java.io.Serial;
import java.time.LocalDate;

/**
 * Represents a specific registration request for the Political Agent role.
 * Binds the applicant to an initial mandate (Political Role and Elected Institution).
 */
public class PoliticalAgentRegistrationRequest extends RegistrationRequest {

    @Serial
    private static final long serialVersionUID = 1L;

    private final String nationalIdNumber;
    private final PoliticalRole politicalRole;
    private final Institution electedAt;
    private final LocalDate mandateStartDate;

    /**
     * Constructs a registration request for a Political Agent.
     *
     * @param name             The applicant's full name.
     * @param email            The applicant's email address.
     * @param password         The applicant's desired password.
     * @param nationalIdNumber The agent's national identification number.
     * @param politicalRole    The political role they were elected to (e.g., DEPUTY).
     * @param electedAt        The institution where they exercise their role.
     * @throws IllegalArgumentException If any of the specific political fields are null or blank.
     */
    public PoliticalAgentRegistrationRequest(String name, String email, String password,
                                             String nationalIdNumber,
                                             PoliticalRole politicalRole,
                                             Institution electedAt,
                                             LocalDate mandateStartDate) {
        super(name, email, password, UserRole.POLITICAL_AGENT);

        if (nationalIdNumber == null || nationalIdNumber.isBlank())
            throw new IllegalArgumentException("National ID number must not be null or blank.");
        NifValidator.validate(nationalIdNumber);
        if (politicalRole == null)
            throw new IllegalArgumentException("Political role must not be null.");
        if (electedAt == null)
            throw new IllegalArgumentException("Elected institution must not be null.");
        if (mandateStartDate == null)
            throw new IllegalArgumentException("Mandate start date must not be null.");

        this.nationalIdNumber = nationalIdNumber;
        this.politicalRole = politicalRole;
        this.electedAt = electedAt;
        this.mandateStartDate = mandateStartDate;
    }

    /**
     * Retrieves the applicant's national ID number.
     *
     * @return The national ID number.
     */
    public String getNationalIdNumber() {
        return nationalIdNumber;
    }

    /**
     * Retrieves the specific political role the agent is applying under.
     *
     * @return The political role.
     */
    public PoliticalRole getPoliticalRole() {
        return politicalRole;
    }

    /**
     * Retrieves the institution where the agent holds their political role.
     *
     * @return The elected institution.
     */
    public Institution getElectedAt() {
        return electedAt;
    }

    /**
     * Retrieves the date on which the mandate officially starts (BR03b).
     *
     * @return The mandate start date.
     */
    public LocalDate getMandateStartDate() {
        return mandateStartDate;
    }
}