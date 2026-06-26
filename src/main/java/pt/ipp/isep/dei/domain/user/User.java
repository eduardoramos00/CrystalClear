package pt.ipp.isep.dei.domain.user;

import java.io.Serial;
import java.io.Serializable;

/**
 * Abstract base class for all platform users.
 * <p>
 * Enforces Business Rule 15 (BR15): Passwords must have at least 7 alphanumeric
 * characters, including at least 3 capital letters and 2 digits.
 * </p>
 */
public abstract class User implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private String name;
    private String email;
    private String password;

    /**
     * Constructs a User and validates the password according to BR15.
     *
     * @param name     The user's full name.
     * @param email    The user's email (unique identifier).
     * @param password The user's password.
     * @throws IllegalArgumentException If any field is invalid or the password fails BR15.
     */
    public User(String name, String email, String password) {
        setName(name);
        setEmail(email);
        setPassword(password);
    }

    /**
     * Validates that the password satisfies BR15 requirements.
     *
     * @param password The password to validate.
     * @throws IllegalArgumentException If the password does not meet the complexity requirements.
     */
    public static void validatePassword(String password) {
        if (password == null || password.length() < 7) {
            throw new IllegalArgumentException("Password must have at least 7 characters.");
        }
        if (!password.matches("[a-zA-Z0-9]+")) {
            throw new IllegalArgumentException("Password must contain only alphanumeric characters.");
        }
        long capitalCount = password.chars().filter(Character::isUpperCase).count();
        if (capitalCount < 3) {
            throw new IllegalArgumentException("Password must contain at least 3 capital letters.");
        }
        long digitCount = password.chars().filter(Character::isDigit).count();
        if (digitCount < 2) {
            throw new IllegalArgumentException("Password must contain at least 2 digits.");
        }
    }

    /**
     * Retrieves the user's name.
     *
     * @return The name.
     */
    public String getName() {
        return name;
    }

    /**
     * Sets the user's name.
     *
     * @param name The new name.
     * @throws IllegalArgumentException If the name is null or blank.
     */
    public void setName(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Name must not be null or blank.");
        }
        this.name = name;
    }

    /**
     * Retrieves the user's email.
     *
     * @return The email address.
     */
    public String getEmail() {
        return email;
    }

    /**
     * Sets the user's email.
     *
     * @param email The new email address.
     * @throws IllegalArgumentException If the email is null or blank.
     */
    public void setEmail(String email) {
        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException("Email must not be null or blank.");
        }
        this.email = email;
    }

    /**
     * Retrieves the user's current password.
     *
     * @return The password string.
     */
    public String getPassword() {
        return password;
    }

    /**
     * Updates the user's password after validation.
     *
     * @param newPassword The new password to set.
     * @throws IllegalArgumentException If the new password fails BR15.
     */
    public void setPassword(String newPassword) {
        validatePassword(newPassword);
        this.password = newPassword;
    }

    @Override
    public String toString() {
        return String.format("%s (%s)", getName(), getEmail());
    }
}