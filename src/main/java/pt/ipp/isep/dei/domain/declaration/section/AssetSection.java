package pt.ipp.isep.dei.domain.declaration.section;

import pt.ipp.isep.dei.domain.declaration.item.AssetItem;
import pt.ipp.isep.dei.domain.utils.Money;

import java.io.Serial;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Represents the section of a declaration dedicated to physical and financial assets
 * (e.g., real estate, vehicles).
 */
public class AssetSection extends Section {

    @Serial
    private static final long serialVersionUID = 1L;

    private final List<AssetItem> items;

    /**
     * Constructs a new, empty asset section.
     */
    public AssetSection() {
        this.items = new ArrayList<>();
    }

    /**
     * Adds a new asset item to this section.
     *
     * @param item The asset item to add.
     * @throws IllegalArgumentException If the provided item is null.
     */
    public void addItem(AssetItem item) {
        if (item == null) {
            throw new IllegalArgumentException("Asset item must not be null.");
        }
        items.add(item);
    }

    /**
     * Retrieves all asset items declared in this section.
     *
     * @return An unmodifiable list of asset items to protect internal state.
     */
    public List<AssetItem> getItems() {
        return Collections.unmodifiableList(items);
    }

    /**
     * Computes the total estimated value of all assets combined.
     * Note: This calculation assumes all asset values are represented in Euros (EUR).
     *
     * @return The total estimated value as a Money object.
     */
    public Money getTotalEstimatedValue() {
        double sum = 0.0;
        String currency = "EUR";

        for (AssetItem item : items) {
            sum += item.getEstimatedValue().getAmount();
        }

        return new Money(sum, currency);
    }

    /**
     * Checks if the section has no asset items (BR10).
     *
     * @return true if the section is empty.
     */
    @Override
    public boolean isEmpty() {
        return items.isEmpty();
    }
}