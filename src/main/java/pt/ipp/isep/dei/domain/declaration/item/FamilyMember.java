package pt.ipp.isep.dei.domain.declaration.item;

import pt.ipp.isep.dei.domain.enums.FamilyRelationshipType;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDate;

/**
 * Represents a family member declared in the Household Section of a Declaration of Interests.
 * Implements AC1 of US06 (Sprint 3).
 */
public class FamilyMember extends Item {

    @Serial
    private static final long serialVersionUID = 1L;

    private final String name;
    private final LocalDate birthDate;
    private final FamilyRelationshipType familyRelationshipType;

    /**
     * Constructs a FamilyMember.
     *
     * @param name                   full name of the family member
     * @param birthDate              date of birth
     * @param familyRelationshipType type of family relationship to the Political Agent
     * @throws IllegalArgumentException if any argument is null or name is blank
     */
    public FamilyMember(String name, LocalDate birthDate, FamilyRelationshipType familyRelationshipType) {
        if (name == null || name.isBlank())
            throw new IllegalArgumentException("Name cannot be null or blank.");
        if (birthDate == null)
            throw new IllegalArgumentException("Birth date cannot be null.");
        if (familyRelationshipType == null)
            throw new IllegalArgumentException("Family relationship type cannot be null.");

        this.name = name;
        this.birthDate = birthDate;
        this.familyRelationshipType = familyRelationshipType;
    }

    /**
     * Returns the full name of the family member.
     *
     * @return name
     */
    public String getName() {
        return name;
    }

    /**
     * Returns the date of birth of the family member.
     *
     * @return birth date
     */
    public LocalDate getBirthDate() {
        return birthDate;
    }

    /**
     * Returns the type of family relationship to the Political Agent.
     *
     * @return family relationship type
     */
    public FamilyRelationshipType getFamilyRelationshipType() {
        return familyRelationshipType;
    }

    /**
     * Returns a textual representation of this family member.
     *
     * @return string with name, birth date and relationship type
     */
    @Override
    public String toString() {
        return name + " | Born: " + birthDate + " | Relationship: " + familyRelationshipType;
    }
}