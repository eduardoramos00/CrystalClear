package pt.ipp.isep.dei.domain.institution;

import java.io.Serial;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * Represents a geographical and administrative municipality (Concelho).
 * A municipality acts as an aggregate that contains one or more parishes (Freguesias).
 */
public class Municipality implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private String name;
    private final List<Parish> parishes;

    /**
     * Constructs a new Municipality.
     *
     * @param name The name of the municipality.
     * @throws IllegalArgumentException If the name is null or blank.
     */
    public Municipality(String name) {
        setName(name);
        this.parishes = new ArrayList<>();
    }

    /**
     * Adds a parish to this municipality's jurisdiction.
     * Prevents the addition of null or duplicate parishes.
     *
     * @param parish The parish to add.
     * @throws IllegalArgumentException If the provided parish is null.
     */
    public void addParish(Parish parish) {
        if (parish == null)
            throw new IllegalArgumentException("Cannot add a null parish.");
        if (!parishes.contains(parish))
            parishes.add(parish);
    }

    /**
     * Retrieves the list of parishes belonging to this municipality.
     *
     * @return An unmodifiable list of parishes to protect internal state.
     */
    public List<Parish> getParishes() {
        return Collections.unmodifiableList(parishes);
    }

    /**
     * Retrieves the name of the municipality.
     *
     * @return The name.
     */
    public String getName() {
        return name;
    }

    /**
     * Sets the name of the municipality.
     *
     * @param name The new name.
     * @throws IllegalArgumentException If the name is null or blank.
     */
    public void setName(String name) {
        if (name == null || name.isBlank())
            throw new IllegalArgumentException("Municipality name must not be null or blank.");
        this.name = name;
    }

    /**
     * Two municipalities are equal if they share the same name (case-insensitive).
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Municipality)) return false;
        Municipality other = (Municipality) o;
        return name.equalsIgnoreCase(other.name);
    }

    @Override
    public int hashCode() {
        return Objects.hash(name.toLowerCase());
    }

    @Override
    public String toString() {
        return String.format("Municipality{name='%s', numberOfParishes=%d}", name, parishes.size());
    }
}