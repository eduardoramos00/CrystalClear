package pt.ipp.isep.dei.ui.console.authorization;

import pt.ipp.isep.dei.controller.AuthenticationController;
import pt.ipp.isep.dei.ui.console.menu.AdminUI;
import pt.ipp.isep.dei.ui.console.menu.CitizenUI;
import pt.ipp.isep.dei.ui.console.menu.EthicsCommitteeUI;
import pt.ipp.isep.dei.ui.console.menu.MenuItem;
import pt.ipp.isep.dei.ui.console.menu.PoliticalAgentUI;
import pt.ipp.isep.dei.ui.console.utils.Utils;
import pt.isep.lei.esoft.auth.mappers.dto.UserRoleDTO;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;

/**
 * Console user interface for the authentication process.
 * Handles the login flow, role selection (if the user has multiple roles),
 * and routing to the appropriate specific UI menu based on the adopted role.
 */
public class AuthenticationUI implements Runnable {
    private final AuthenticationController ctrl;

    /**
     * Constructs a new AuthenticationUI.
     */
    public AuthenticationUI() {
        ctrl = new AuthenticationController();
    }

    /**
     * Executes the authentication process.
     */
    @Override
    public void run() {
        boolean success = doLogin();

        if (success) {
            List<UserRoleDTO> roles = this.ctrl.getUserRoles();
            if ((roles == null) || (roles.isEmpty())) {
                System.out.println("[ERROR] No roles assigned to this user.");
            } else {
                UserRoleDTO role = selectsRole(roles);
                if (!Objects.isNull(role)) {
                    List<MenuItem> rolesUI = getMenuItemForRoles();
                    this.redirectToRoleUI(rolesUI, role);
                } else {
                    System.out.println("[ERROR] No role selected. Login cancelled.");
                }
            }
        }
        this.logout();
    }

    /**
     * Maps the system's user roles to their respective UI menus.
     *
     * @return A list of MenuItems connecting roles to menus.
     */
    private List<MenuItem> getMenuItemForRoles() {
        List<MenuItem> rolesUI = new ArrayList<>();
        rolesUI.add(new MenuItem(AuthenticationController.ROLE_ADMIN, new AdminUI()));
        rolesUI.add(new MenuItem(AuthenticationController.ROLE_POLITICAL_AGENT, new PoliticalAgentUI()));
        rolesUI.add(new MenuItem(AuthenticationController.ROLE_JOURNALIST, new pt.ipp.isep.dei.ui.console.menu.JournalistUI()));
        rolesUI.add(new MenuItem(AuthenticationController.ROLE_ETHICS_COMMITTEE, new EthicsCommitteeUI()));
        rolesUI.add(new MenuItem(AuthenticationController.ROLE_CITIZEN, new CitizenUI()));

        return rolesUI;
    }

    /**
     * Prompts the user for their credentials and attempts to log them in.
     * The user has a maximum of 3 attempts before being locked out of the flow.
     * Allows cancellation by leaving the email field blank.
     *
     * @return true if the login was successful, false otherwise.
     */
    private boolean doLogin() {
        System.out.println("\n\n--- LOGIN ------------------------------");

        int maxAttempts = 3;
        boolean success = false;
        do {
            maxAttempts--;

            String id = Utils.readLineFromConsole("Enter Email (or press Enter to cancel): ");

            if (id == null || id.trim().isEmpty()) {
                System.out.println("Login cancelled.");
                return false;
            }

            String pwd = Utils.readPasswordFromConsole("Enter Password: ");

            success = ctrl.doLogin(id, pwd);
            if (!success) {
                System.out.println("[ERROR] Invalid Email and/or Password.");
                System.out.println("You have " + maxAttempts + " more attempt(s).");
            }

        } while (!success && maxAttempts > 0);
        return success;
    }

    /**
     * Logs the current user out of the system session.
     */
    private void logout() {
        ctrl.doLogout();
    }

    /**
     * Routes the user to the correct menu UI based on the selected role.
     *
     * @param rolesUI The mapped list of Role UIs.
     * @param role    The role selected by the user.
     */
    private void redirectToRoleUI(List<MenuItem> rolesUI, UserRoleDTO role) {
        boolean found = false;
        Iterator<MenuItem> it = rolesUI.iterator();
        while (it.hasNext() && !found) {
            MenuItem item = it.next();
            found = item.hasDescription(role.getDescription());
            if (found) {
                item.run();
            }
        }
        if (!found) {
            System.out.println("[ERROR] There is no UI for users with role '" + role.getDescription() + "'");
        }
    }

    /**
     * Automatically selects a role if the user only has one.
     * Otherwise, prompts the user to select which role they want to use for the session.
     *
     * @param roles The list of roles assigned to the user.
     * @return The selected user role.
     */
    private UserRoleDTO selectsRole(List<UserRoleDTO> roles) {
        if (roles.size() == 1) {
            return roles.get(0);
        } else {
            return (UserRoleDTO) Utils.showAndSelectOne(roles, "Select a user role for this session:");
        }
    }
}