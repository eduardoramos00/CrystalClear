package pt.ipp.isep.dei.domain.declaration.section;

import java.io.Serial;
import java.io.Serializable;

/**
 * Abstract base class for all sections within a Declaration of Interests.
 * A Declaration is composed of four distinct sections (Positions, Incomes, Assets, Businesses).
 * <p>
 * Enforces Business Rule 10 (BR10): All sections may be left blank (empty) if the
 * Political Agent has nothing to declare for that specific category.
 * </p>
 */
public abstract class Section implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * Checks if the section contains any declared items.
     *
     * @return true if the section has no items, false otherwise.
     */
    public abstract boolean isEmpty();
}