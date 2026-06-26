package pt.ipp.isep.dei.domain.user;

import java.io.Serial;

/**
 * Represents a Journalist user who can access expanded platform features
 * and verified public data.
 */
public class Journalist extends User {

    @Serial
    private static final long serialVersionUID = 1L;

    private String pressCardNumber;

    /**
     * Constructs a Journalist.
     *
     * @param name            The journalist's name.
     * @param email           The journalist's email.
     * @param password        The journalist's password.
     * @param pressCardNumber The professional press card number.
     */
    public Journalist(String name, String email, String password, String pressCardNumber) {
        super(name, email, password);
        setPressCardNumber(pressCardNumber);
    }

    /**
     * Retrieves the journalist's press card number.
     *
     * @return The press card number.
     */
    public String getPressCardNumber() {
        return pressCardNumber;
    }

    /**
     * Sets the journalist's press card number.
     *
     * @param pressCardNumber The card number to set.
     * @throws IllegalArgumentException If the card number is null or blank.
     */
    public void setPressCardNumber(String pressCardNumber) {
        if (pressCardNumber == null || pressCardNumber.isBlank()) {
            throw new IllegalArgumentException("Press card number cannot be empty.");
        }
        this.pressCardNumber = pressCardNumber;
    }

    @Override
    public String toString() {
        return String.format("%s, pressCardNumber='%s'", super.toString(), pressCardNumber);
    }
}