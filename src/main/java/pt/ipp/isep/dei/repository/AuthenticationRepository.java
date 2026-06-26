package pt.ipp.isep.dei.repository;

import pt.isep.lei.esoft.auth.AuthFacade;
import pt.isep.lei.esoft.auth.UserSession;

import java.io.Serial;
import java.io.Serializable;

/**
 * Adapter over the {@link AuthFacade} provided by the auth library. It exposes
 * the authentication primitives used throughout the system (login, logout,
 * session retrieval, role and user registration) without leaking the
 * underlying facade to the rest of the codebase.
 */
public class AuthenticationRepository implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private transient AuthFacade authenticationFacade; // transient — não é serializado

    /**
     * Creates a new repository, instantiating the underlying {@link AuthFacade}.
     */
    public AuthenticationRepository() {
        authenticationFacade = new AuthFacade();
    }

    /**
     * Reinitialises the transient AuthFacade after deserialization,
     * repopulating it from the saved UserRepository data.
     *
     * @param userRepository the repository containing all persisted users
     */
    public void reinitialize(UserRepository userRepository) {
        this.authenticationFacade = new AuthFacade();

        // Recriar os roles
        addUserRole(pt.ipp.isep.dei.controller.AuthenticationController.ROLE_ADMIN,
                pt.ipp.isep.dei.controller.AuthenticationController.ROLE_ADMIN);
        addUserRole(pt.ipp.isep.dei.controller.AuthenticationController.ROLE_POLITICAL_AGENT,
                pt.ipp.isep.dei.controller.AuthenticationController.ROLE_POLITICAL_AGENT);
        addUserRole(pt.ipp.isep.dei.controller.AuthenticationController.ROLE_JOURNALIST,
                pt.ipp.isep.dei.controller.AuthenticationController.ROLE_JOURNALIST);
        addUserRole(pt.ipp.isep.dei.controller.AuthenticationController.ROLE_ETHICS_COMMITTEE,
                pt.ipp.isep.dei.controller.AuthenticationController.ROLE_ETHICS_COMMITTEE);
        addUserRole(pt.ipp.isep.dei.controller.AuthenticationController.ROLE_CITIZEN,
                pt.ipp.isep.dei.controller.AuthenticationController.ROLE_CITIZEN);

        // Recriar os utilizadores a partir do UserRepository
        for (pt.ipp.isep.dei.domain.user.User user : userRepository.findAll()) {
            String role = resolveRole(user);
            addUserWithRole(user.getName(), user.getEmail(), user.getPassword(), role);
        }
    }

    private String resolveRole(pt.ipp.isep.dei.domain.user.User user) {
        if (user instanceof pt.ipp.isep.dei.domain.user.Administrator)
            return pt.ipp.isep.dei.controller.AuthenticationController.ROLE_ADMIN;
        if (user instanceof pt.ipp.isep.dei.domain.user.PoliticalAgent)
            return pt.ipp.isep.dei.controller.AuthenticationController.ROLE_POLITICAL_AGENT;
        if (user instanceof pt.ipp.isep.dei.domain.user.Journalist)
            return pt.ipp.isep.dei.controller.AuthenticationController.ROLE_JOURNALIST;
        if (user instanceof pt.ipp.isep.dei.domain.user.EthicsCommitteeMember)
            return pt.ipp.isep.dei.controller.AuthenticationController.ROLE_ETHICS_COMMITTEE;
        if (user instanceof pt.ipp.isep.dei.domain.user.Citizen)
            return pt.ipp.isep.dei.controller.AuthenticationController.ROLE_CITIZEN;
        throw new IllegalArgumentException("Unknown user type: " + user.getClass());
    }

    /**
     * Attempts to log in the user with the provided credentials.
     *
     * @param email user email
     * @param pwd   user password
     * @return {@code true} if the login succeeded, {@code false} otherwise
     */
    public boolean doLogin(String email, String pwd) {
        return authenticationFacade.doLogin(email, pwd).isLoggedIn();
    }

    /**
     * Terminates the current user session.
     */
    public void doLogout() {
        authenticationFacade.doLogout();
    }

    /**
     * @return the active {@link UserSession}.
     */
    public UserSession getCurrentUserSession() {
        return authenticationFacade.getCurrentUserSession();
    }

    /**
     * Registers a new role in the authentication store.
     *
     * @param id          role identifier
     * @param description role description
     * @return {@code true} if the role was registered, {@code false} if it already existed
     */
    public boolean addUserRole(String id, String description) {
        return authenticationFacade.addUserRole(id, description);
    }

    /**
     * Registers a user already associated with a role.
     *
     * @param name   user name
     * @param email  user email (login)
     * @param pwd    user password
     * @param roleId role identifier
     * @return {@code true} if the user was registered successfully
     */
    public boolean addUserWithRole(String name, String email, String pwd, String roleId) {
        return authenticationFacade.addUserWithRole(name, email, pwd, roleId);
    }
}