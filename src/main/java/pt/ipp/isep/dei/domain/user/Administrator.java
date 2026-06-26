package pt.ipp.isep.dei.domain.user;

import java.io.Serial;

/**
 * Represents a user with Administrative privileges, responsible for
 * managing registration requests and platform settings.
 */
public class Administrator extends User {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * Constructs an Administrator.
     *
     * @param name     The admin's name.
     * @param email    The admin's email.
     * @param password The admin's password.
     */
    public Administrator(String name, String email, String password) {
        super(name, email, password);
    }
}