package pt.ipp.isep.dei.controller;

import pt.ipp.isep.dei.repository.AuthenticationRepository;
import pt.ipp.isep.dei.repository.Repositories;
import pt.isep.lei.esoft.auth.mappers.dto.UserRoleDTO;

import java.util.List;

/**
 * Controller responsible for the authentication flow: login, logout and
 * retrieval of the current user's session information.
 *
 * <p>This controller wraps the {@link AuthenticationRepository} provided by
 * the auth library and exposes the role constants used across the system to
 * gate access to user-story specific menus.</p>
 */
public class AuthenticationController {

    /** Role identifying the system administrator. */
    public static final String ROLE_ADMIN = "ADMINISTRATOR";
    /** Role identifying a registered political agent. */
    public static final String ROLE_POLITICAL_AGENT = "POLITICAL_AGENT";
    /** Role identifying a registered journalist. */
    public static final String ROLE_JOURNALIST = "JOURNALIST";
    /** Role identifying a citizen user. */
    public static final String ROLE_CITIZEN = "CITIZEN";
    /** Role identifying a member of the ethics committee. */
    public static final String ROLE_ETHICS_COMMITTEE = "ETHICS_COMMITTEE_MEMBER";

    private final AuthenticationRepository authenticationRepository;

    /**
     * Builds the controller using the singleton {@link Repositories} bootstrap
     * to obtain the underlying {@link AuthenticationRepository}.
     */
    public AuthenticationController() {
        this.authenticationRepository = Repositories.getInstance().getAuthenticationRepository();
    }

    /**
     * Attempts to authenticate a user with the supplied credentials.
     *
     * @param email user email
     * @param pwd   user password
     * @return {@code true} if authentication succeeded, {@code false} otherwise
     */
    public boolean doLogin(String email, String pwd) {
        try {
            return authenticationRepository.doLogin(email, pwd);
        } catch (IllegalArgumentException ex) {
            return false;
        }
    }

    /**
     * Returns the roles associated with the currently authenticated user.
     *
     * @return list of {@link UserRoleDTO} for the current session, or
     *         {@code null} when no user is logged in
     */
    public List<UserRoleDTO> getUserRoles() {
        if (authenticationRepository.getCurrentUserSession().isLoggedIn()) {
            return authenticationRepository.getCurrentUserSession().getUserRoles();
        }
        return null;
    }

    /**
     * Terminates the current user session.
     */
    public void doLogout() {
        authenticationRepository.doLogout();
    }

    /**
     * Returns the email of the user currently logged in.
     *
     * @return the email address of the active user, or {@code null} when no
     *         user is logged in
     */
    public String getCurrentUserEmail() {
        if (authenticationRepository.getCurrentUserSession().isLoggedIn()) {
            return authenticationRepository.getCurrentUserSession().getUserId().getEmail();
        }
        return null;
    }
}