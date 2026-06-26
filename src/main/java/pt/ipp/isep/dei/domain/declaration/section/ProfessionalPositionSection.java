package pt.ipp.isep.dei.domain.declaration.section;

import pt.ipp.isep.dei.domain.declaration.item.ProfessionalPositionItem;

import java.io.Serial;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Represents the section of a declaration dedicated to professional positions
 * and roles held by the political agent within institutions.
 */
public class ProfessionalPositionSection extends Section {

    @Serial
    private static final long serialVersionUID = 1L;

    private final List<ProfessionalPositionItem> items;

    /**
     * Constructs a new, empty professional position section.
     */
    public ProfessionalPositionSection() {
        this.items = new ArrayList<>();
    }

    /**
     * Adds a professional position item to this section.
     *
     * @param item The professional position item to add.
     * @throws IllegalArgumentException If the provided item is null.
     */
    public void addItem(ProfessionalPositionItem item) {
        if (item == null) {
            throw new IllegalArgumentException("Position item must not be null.");
        }
        items.add(item);
    }

    /**
     * Retrieves all professional positions declared in this section.
     *
     * @return An unmodifiable list of professional position items.
     */
    public List<ProfessionalPositionItem> getItems() {
        return Collections.unmodifiableList(items);
    }

    /**
     * Checks if the section has no professional position items (BR10).
     *
     * @return true if the section is empty.
     */
    @Override
    public boolean isEmpty() {
        return items.isEmpty();
    }
}