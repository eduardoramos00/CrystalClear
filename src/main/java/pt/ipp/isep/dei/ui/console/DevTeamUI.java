package pt.ipp.isep.dei.ui.console;

/**
 * Console user interface that displays the names and contact information
 * of the development team members.
 */
public class DevTeamUI implements Runnable {

    /**
     * Constructs a new DevTeamUI.
     */
    public DevTeamUI() {
        // Empty constructor
    }

    /**
     * Executes the UI action, printing the team details to the console.
     */
    @Override
    public void run() {
        System.out.println("\n");
        System.out.println("--- DEVELOPMENT TEAM -------------------");
        System.out.println("  Gabriel Sousa - 1231076@isep.ipp.pt");
        System.out.println("  Diogo Fraga   - 1230830@isep.ipp.pt");
        System.out.println("  Tiago Silva   - 1231366@isep.ipp.pt");
        System.out.println("  Eduardo Ramos - 1231367@isep.ipp.pt");
        System.out.println("----------------------------------------\n");
    }
}