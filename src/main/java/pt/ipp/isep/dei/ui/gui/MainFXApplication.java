package pt.ipp.isep.dei.ui.gui;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;
import pt.ipp.isep.dei.Bootstrap;
import pt.ipp.isep.dei.repository.PersistenceManager;
import pt.ipp.isep.dei.repository.Repositories;

/**
 * JavaFX application entry point.
 * Bootstraps demo data and opens the login screen.
 * Run with: mvn javafx:run
 */
public class MainFXApplication extends Application {

    private static final String CSS_PATH  = "/pt/ipp/isep/dei/ui/gui/styles.css";
    private static final String FXML_PATH = "/pt/ipp/isep/dei/ui/gui/Login.fxml";

    @Override
    public void start(Stage primaryStage) throws Exception {
        Repositories saved = PersistenceManager.load();
        if (saved != null) {
            Repositories.setInstance(saved);
            saved.getAuthenticationRepository()
                    .reinitialize(saved.getUserRepository());
            // Top-up Portugal locations (no-op for entries already present)
            new Bootstrap().ensurePortugalLocations();
        } else {
            new Bootstrap().run();
        }

        Runtime.getRuntime().addShutdownHook(
                new Thread(() -> PersistenceManager.save(Repositories.getInstance())));

        FXMLLoader loader = new FXMLLoader(getClass().getResource(FXML_PATH));
        Scene scene = new Scene(loader.load(), 1280, 760);
        scene.getStylesheets().add(getClass().getResource(CSS_PATH).toExternalForm());

        primaryStage.setTitle("Portal de Transparencia — G143");
        primaryStage.setScene(scene);
        primaryStage.setMinWidth(1024);
        primaryStage.setMinHeight(640);
        primaryStage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}