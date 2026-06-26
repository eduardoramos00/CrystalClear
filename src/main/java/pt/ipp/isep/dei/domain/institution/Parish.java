package pt.ipp.isep.dei.domain.institution;

import java.io.Serial;
import java.io.Serializable;
import java.util.Objects;

/**
 * Represents a geographical and administrative parish (Freguesia).
 * Parishes are subdivisions of a {@link Municipality} (BR22).
 */
public class Parish implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private String name;
    private final Municipality municipality;

    /**
     * Constructs a new parish belonging to a specific municipality (BR22).
     *
     * @param name         The name of the parish.
     * @param municipality The municipality this parish belongs to.
     * @throws IllegalArgumentException If the name is null or blank, or municipality is null.
     */
    public Parish(String name, Municipality municipality) {
        setName(name);
        if (municipality == null)
            throw new IllegalArgumentException("A parish must belong to a municipality.");
        this.municipality = municipality;
    }

    /**
     * Retrieves the name of the parish.
     *
     * @return The parish name.
     */
    public String getName() {
        return name;
    }

    /**
     * Retrieves the municipality this parish belongs to (BR22).
     *
     * @return The municipality.
     */
    public Municipality getMunicipality() {
        return municipality;
    }

    /**
     * Sets the name of the parish.
     *
     * @param name The new parish name.
     * @throws IllegalArgumentException If the name is null or blank.
     */
    public void setName(String name) {
        if (name == null || name.isBlank())
            throw new IllegalArgumentException("The parish name cannot be blank.");
        this.name = name;
    }

    /**
     * Two parishes are equal if they share the same name (case-insensitive)
     * within the same municipality.
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Parish)) return false;
        Parish other = (Parish) o;
        return name.equalsIgnoreCase(other.name)
                && municipality.equals(other.municipality);
    }

    @Override
    public int hashCode() {
        return Objects.hash(name.toLowerCase(), municipality);
    }

    @Override
    public String toString() {
        return String.format("%s (%s)", name, municipality.getName());
    }
}