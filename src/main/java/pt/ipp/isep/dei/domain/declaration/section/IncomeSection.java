package pt.ipp.isep.dei.domain.declaration.section;

import pt.ipp.isep.dei.domain.declaration.item.IncomeItem;
import pt.ipp.isep.dei.domain.utils.Money;

import java.io.Serial;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Represents the section of a declaration dedicated to various sources of income
 * (e.g., salaries, rentals, dividends).
 */
public class IncomeSection extends Section {

    @Serial
    private static final long serialVersionUID = 1L;

    private final List<IncomeItem> items;

    /**
     * Constructs a new, empty income section.
     */
    public IncomeSection() {
        this.items = new ArrayList<>();
    }

    /**
     * Adds an income item to this section.
     *
     * @param item The income item to add.
     * @throws IllegalArgumentException If the provided item is null.
     */
    public void addItem(IncomeItem item) {
        if (item == null) {
            throw new IllegalArgumentException("Income item must not be null.");
        }
        items.add(item);
    }

    /**
     * Retrieves all income items declared in this section.
     *
     * @return An unmodifiable list of income items.
     */
    public List<IncomeItem> getItems() {
        return Collections.unmodifiableList(items);
    }

    /**
     * Computes the total combined amount of all declared incomes.
     * Note: Assumes all income amounts are in Euros (EUR).
     *
     * @return The total income amount as a Money object.
     */
    public Money getTotalAmount() {
        double sum = 0.0;
        String currency = "EUR";

        for (IncomeItem item : items) {
            sum += item.getAmount().getAmount();
        }

        return new Money(sum, currency);
    }

    /**
     * Checks if the section has no income items (BR10).
     *
     * @return true if the section is empty.
     */
    @Override
    public boolean isEmpty() {
        return items.isEmpty();
    }
}