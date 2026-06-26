package pt.ipp.isep.dei.domain.user;

import pt.ipp.isep.dei.domain.mandate.Mandate;

import java.io.Serial;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Represents a Political Agent user, who is required to submit
 * asset and income declarations during their mandates.
 */
public class PoliticalAgent extends User {

    @Serial
    private static final long serialVersionUID = 1L;

    private final String nationalIdNumber;
    private final List<Mandate> mandates;

    /**
     * Constructs a Political Agent.
     *
     * @param name             The agent's name.
     * @param email            The agent's email.
     * @param password         The agent's password.
     * @param nationalIdNumber The agent's national identification number.
     * @throws IllegalArgumentException If the ID number is blank.
     */
    public PoliticalAgent(String name, String email, String password, String nationalIdNumber) {
        super(name, email, password);
        if (nationalIdNumber == null || nationalIdNumber.isBlank()) {
            throw new IllegalArgumentException("The national identification number cannot be blank.");
        }
        this.nationalIdNumber = nationalIdNumber;
        this.mandates = new ArrayList<>();
    }

    /**
     * Adds a new mandate to the agent's professional history.
     *
     * @param mandate The mandate to add.
     * @throws IllegalArgumentException If the mandate is null.
     */
    public void addMandate(Mandate mandate) {
        if (mandate == null) {
            throw new IllegalArgumentException("The mandate cannot be null.");
        }
        this.mandates.add(mandate);
    }

    /**
     * Retrieves an unmodifiable view of the agent's mandates.
     *
     * @return A list of mandates.
     */
    public List<Mandate> getMandates() {
        return Collections.unmodifiableList(mandates);
    }

    /**
     * Retrieves the agent's national identification number.
     *
     * @return The ID number.
     */
    public String getNationalIdNumber() {
        return nationalIdNumber;
    }
}