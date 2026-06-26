package pt.ipp.isep.dei.domain.declaration.section;

import pt.ipp.isep.dei.domain.declaration.item.FamilyMember;

import java.io.Serial;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Section of a Declaration of Interests that declares the Political Agent's household.
 * Includes partner, descendants, and any other family members the agent wishes to declare.
 * Implements AC1 of US06 (Sprint 3).
 * Enforces BR10: may be left blank if the agent has no household members to declare.
 */
public class HouseholdSection extends Section {

    @Serial
    private static final long serialVersionUID = 1L;

    private final List<FamilyMember> familyMembers;

    /**
     * Constructs an empty HouseholdSection.
     */
    public HouseholdSection() {
        this.familyMembers = new ArrayList<>();
    }

    /**
     * Adds a family member to this section.
     *
     * @param member the family member to add
     * @throws IllegalArgumentException if member is null
     */
    public void addItem(FamilyMember member) {
        if (member == null)
            throw new IllegalArgumentException("Family member cannot be null.");
        familyMembers.add(member);
    }

    /**
     * Returns an unmodifiable list of declared family members.
     *
     * @return list of family members
     */
    public List<FamilyMember> getItems() {
        return Collections.unmodifiableList(familyMembers);
    }

    /**
     * Checks whether this section has no declared family members (BR10).
     *
     * @return true if the section is empty, false otherwise
     */
    @Override
    public boolean isEmpty() {
        return familyMembers.isEmpty();
    }
}