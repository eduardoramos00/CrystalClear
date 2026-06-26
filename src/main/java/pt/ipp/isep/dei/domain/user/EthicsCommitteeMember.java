package pt.ipp.isep.dei.domain.user;

import java.io.Serial;

/**
 * Represents a user who is part of the Ethics Committee,
 * responsible for reviewing and processing complaints.
 */
public class EthicsCommitteeMember extends User {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * Constructs an Ethics Committee Member.
     *
     * @param name     The member's name.
     * @param email    The member's email.
     * @param password The member's password.
     */
    public EthicsCommitteeMember(String name, String email, String password) {
        super(name, email, password);
    }
}