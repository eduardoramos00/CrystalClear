package pt.ipp.isep.dei.service.email;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

/**
 * Factory that reads {@code config/email.properties} from the classpath and
 * returns the configured {@link EmailNotificationService} implementation (AC2).
 *
 * <p>The configuration file must contain the key {@code email.provider} with one
 * of the following values (case-insensitive):
 * <ul>
 *   <li>{@code gmail} — {@link GmailEmailService}</li>
 *   <li>{@code dei}   — {@link DeiEmailService}</li>
 * </ul>
 * Switching providers requires only editing the configuration file; no
 * source-code changes are needed.</p>
 */
public class EmailServiceFactory {

    private static final String CONFIG_FILE = "config/email.properties";
    private static final String PROVIDER_KEY = "email.provider";

    private EmailServiceFactory() {}

    /**
     * Creates and returns the {@link EmailNotificationService} implementation
     * defined in the configuration file.
     *
     * @return the configured email service
     * @throws IllegalStateException    if the configuration file is missing or malformed
     * @throws IllegalArgumentException if the specified provider is unknown
     */
    public static EmailNotificationService create() {
        String provider = loadProvider();
        switch (provider.toLowerCase()) {
            case "gmail":
                return new GmailEmailService();
            case "dei":
                return new DeiEmailService();
            default:
                throw new IllegalArgumentException(
                        "Unknown email provider '" + provider + "' in " + CONFIG_FILE
                        + ". Valid values: gmail, dei");
        }
    }

    private static String loadProvider() {
        Properties props = new Properties();
        try (InputStream is = EmailServiceFactory.class
                .getClassLoader().getResourceAsStream(CONFIG_FILE)) {
            if (is == null)
                throw new IllegalStateException(
                        "Email configuration file not found on classpath: " + CONFIG_FILE);
            props.load(is);
            String provider = props.getProperty(PROVIDER_KEY);
            if (provider == null || provider.isBlank())
                throw new IllegalStateException(
                        "Property '" + PROVIDER_KEY + "' is missing or empty in " + CONFIG_FILE);
            return provider.trim();
        } catch (IOException e) {
            throw new IllegalStateException(
                    "Failed to read email configuration: " + e.getMessage(), e);
        }
    }
}
