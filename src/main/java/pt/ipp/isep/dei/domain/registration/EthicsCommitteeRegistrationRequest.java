package pt.ipp.isep.dei.domain.registration;

import pt.ipp.isep.dei.domain.enums.UserRole;

import java.io.Serial;

/**
 * Represents a specific registration request for the Ethics Committee Member role.
 */
public class EthicsCommitteeRegistrationRequest extends RegistrationRequest {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * Constructs a registration request for an Ethics Committee Member.
     *
     * @param name     The applicant's full name.
     * @param email    The applicant's email address.
     * @param password The applicant's desired password.
     */
    public EthicsCommitteeRegistrationRequest(String name, String email, String password) {
        super(name, email, password, UserRole.ETHICS_COMMITTEE_MEMBER);
    }
}