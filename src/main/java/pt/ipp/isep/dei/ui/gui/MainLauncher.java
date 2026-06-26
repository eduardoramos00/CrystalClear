package pt.ipp.isep.dei.ui.gui;

/**
 * Non-Application wrapper needed so the fat-JAR manifest can name this class
 * instead of MainFXApplication (which extends Application — naming it directly
 * in the manifest causes a module-system error on Java 17+).
 */
public class MainLauncher {

    public static void main(String[] args) {
        MainFXApplication.main(args);
    }
}
