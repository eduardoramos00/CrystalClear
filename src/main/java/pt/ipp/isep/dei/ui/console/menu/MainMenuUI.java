package pt.ipp.isep.dei.ui.console.menu;

import pt.ipp.isep.dei.ui.console.DevTeamUI;
import pt.ipp.isep.dei.ui.console.RegisterUserUI;
import pt.ipp.isep.dei.ui.console.authorization.AuthenticationUI;
import pt.ipp.isep.dei.ui.console.utils.Utils;

import java.util.ArrayList;
import java.util.List;

/**
 * The main entry point menu of the console application.
 * Provides access to user registration, system login, and team information.
 */
public class MainMenuUI implements Runnable {

    public MainMenuUI() {
        // Empty constructor
    }

    public void run() {
        List<MenuItem> options = new ArrayList<>();

        options.add(new MenuItem("Request Platform Registration", new RegisterUserUI()));
        options.add(new MenuItem("Log In", new AuthenticationUI()));
        options.add(new MenuItem("About the Development Team", new DevTeamUI()));

        int option = 0;
        do {
            option = Utils.showAndSelectIndex(options, "\n\n--- MAIN MENU --------------------------");

            if ((option >= 0) && (option < options.size())) {
                options.get(option).run();
            }
        } while (option != -1);
    }
}