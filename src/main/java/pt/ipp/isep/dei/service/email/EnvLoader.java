package pt.ipp.isep.dei.service.email;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

/**
 * Minimal loader for {@code .env} files located at the working directory root.
 * Reads {@code KEY=VALUE} pairs, ignoring blank lines and {@code #} comments.
 */
class EnvLoader {

    private EnvLoader() {}

    /**
     * Loads the {@code .env} file and returns its entries as a map.
     *
     * @return map of key → value; empty if the file does not exist
     */
    static Map<String, String> load() {
        Map<String, String> env = new HashMap<>();
        File file = new File(".env");
        if (!file.exists()) return env;

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty() || line.startsWith("#")) continue;
                int sep = line.indexOf('=');
                if (sep < 1) continue;
                String key   = line.substring(0, sep).trim();
                String value = line.substring(sep + 1).trim();
                env.put(key, value);
            }
        } catch (IOException e) {
            System.err.println("[EnvLoader] Warning: could not read .env — " + e.getMessage());
        }
        return env;
    }
}
