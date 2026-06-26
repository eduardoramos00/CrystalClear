package pt.ipp.isep.dei.repository;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * Handles serialization and deserialization of the application's
 * repository state to guarantee data persistence between runs.
 */
public class PersistenceManager {

    private static final String FILE_PATH = "data/repositories.ser";

    private PersistenceManager() {}

    /**
     * Serializes the current Repositories instance to disk.
     *
     * @param repos the Repositories singleton to persist
     */
    public static void save(Repositories repos) {
        try {
            Path path = Paths.get(FILE_PATH);
            Files.createDirectories(path.getParent());
            try (ObjectOutputStream oos =
                         new ObjectOutputStream(new FileOutputStream(path.toFile()))) {
                oos.writeObject(repos);
                System.out.println("[PersistenceManager] State saved successfully.");
            }
        } catch (IOException e) {
            System.err.println("[PersistenceManager] Failed to save state: " + e.getMessage());
        }
    }

    /**
     * Deserializes the Repositories instance from disk.
     *
     * @return the loaded Repositories, or {@code null} if no save file exists
     */
    public static Repositories load() {
        File file = new File(FILE_PATH);
        if (!file.exists()) return null;

        try (ObjectInputStream ois =
                     new ObjectInputStream(new FileInputStream(file))) {
            Repositories repos = (Repositories) ois.readObject();
            System.out.println("[PersistenceManager] State loaded successfully.");
            return repos;
        } catch (IOException | ClassNotFoundException e) {
            System.err.println("[PersistenceManager] Failed to load state: " + e.getMessage());
            return null;
        }
    }
}