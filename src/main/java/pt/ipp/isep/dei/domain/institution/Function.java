package pt.ipp.isep.dei.domain.institution;

import java.io.Serial;
import java.io.Serializable;

/**
 * Represents a specific function or professional position held by an individual
 * within an institution (e.g., "Presidente da Câmara", "Vereador").
 */
public class Function implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private final String name;

    /**
     * Constructs a new function.
     *
     * @param name The name of the function or position.
     * @throws IllegalArgumentException If the function name is null or blank.
     */
    public Function(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("The function name cannot be blank.");
        }
        this.name = name;
    }

    /**
     * Retrieves the name of the function.
     *
     * @return The function name.
     */
    public String getName() {
        return name;
    }

    /**
     * Returns a textual representation of the function.
     *
     * @return The function name.
     */
    @Override
    public String toString() {
        return name;
    }
}