package pt.ipp.isep.dei.domain.declaration.section;

import pt.ipp.isep.dei.domain.declaration.item.BusinessParticipationItem;
import pt.ipp.isep.dei.domain.utils.Money;

import java.io.Serial;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Represents the section of a declaration dedicated to business participations,
 * quotas, and shares in companies.
 */
public class BusinessParticipationSection extends Section {

    @Serial
    private static final long serialVersionUID = 1L;

    private final List<BusinessParticipationItem> items;

    /**
     * Constructs a new, empty business participation section.
     */
    public BusinessParticipationSection() {
        this.items = new ArrayList<>();
    }

    /**
     * Adds a business participation item to this section.
     *
     * @param item The business participation item to add.
     * @throws IllegalArgumentException If the provided item is null.
     */
    public void addItem(BusinessParticipationItem item) {
        if (item == null) {
            throw new IllegalArgumentException("Business Participation item must not be null.");
        }
        items.add(item);
    }

    /**
     * Retrieves all business participations declared in this section.
     *
     * @return An unmodifiable list of business participation items.
     */
    public List<BusinessParticipationItem> getItems() {
        return Collections.unmodifiableList(items);
    }

    /**
     * Computes the total initial acquisition cost of all business participations.
     * Note: Assumes all costs are in Euros (EUR).
     *
     * @return The total acquisition cost as a Money object.
     */
    public Money getTotalAcquisitionCost() {
        double sum = 0.0;
        String currency = "EUR";

        for (BusinessParticipationItem item : items) {
            sum += item.getAcquisitionCost().getAmount();
        }

        return new Money(sum, currency);
    }

    /**
     * Computes the total current market value of all business participations.
     * Note: Assumes all market values are in Euros (EUR).
     *
     * @return The total market value as a Money object.
     */
    public Money getTotalMarketValue() {
        double sum = 0.0;
        String currency = "EUR";

        for (BusinessParticipationItem item : items) {
            sum += item.getMarketValue().getAmount();
        }

        return new Money(sum, currency);
    }

    /**
     * Checks if the section has no business participation items (BR10).
     *
     * @return true if the section is empty.
     */
    @Override
    public boolean isEmpty() {
        return items.isEmpty();
    }
}