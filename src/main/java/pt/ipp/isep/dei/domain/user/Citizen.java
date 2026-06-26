package pt.ipp.isep.dei.domain.user;

import java.io.Serial;

/**
 * Represents a Citizen user who can submit complaints and view public information.
 */
public class Citizen extends User {

    @Serial
    private static final long serialVersionUID = 1L;

    private String nationalIdNumber;

    /**
     * Constructs a Citizen.
     *
     * @param name             The citizen's name.
     * @param email            The citizen's email.
     * @param password         The citizen's password.
     * @param nationalIdNumber The citizen's national ID number.
     */
    public Citizen(String name, String email, String password, String nationalIdNumber) {
        super(name, email, password);
        setNationalIdNumber(nationalIdNumber);
    }

    /**
     * Retrieves the citizen's national ID number.
     *
     * @return The ID number.
     */
    public String getNationalIdNumber() {
        return nationalIdNumber;
    }

    /**
     * Sets the citizen's national ID number.
     *
     * @param nationalIdNumber The ID number to set.
     * @throws IllegalArgumentException If the ID is null or blank.
     */
    public void setNationalIdNumber(String nationalIdNumber) {
        if (nationalIdNumber == null || nationalIdNumber.isBlank()) {
            throw new IllegalArgumentException("National ID number must not be null or blank.");
        }
        this.nationalIdNumber = nationalIdNumber;
    }

    @Override
    public String toString() {
        return String.format("%s, nationalIdNumber='%s'", super.toString(), nationalIdNumber);
    }
}