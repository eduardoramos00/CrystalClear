package pt.ipp.isep.dei.domain.enums;

/**
 * Represents the type of family relationship between a Political Agent
 * and a household member declared in a Declaration of Interest.
 */
public enum FamilyRelationshipType {
    /**
     * Represents a spouse or partner relationship.
     */
    SPOUSE,

    /**
     * Represents a child or descendant relationship.
     */
    CHILD,

    /**
     * Represents a parent relationship.
     */
    PARENT,

    /**
     * Represents a sibling relationship.
     */
    SIBLING,

    /**
     * Represents a grandchild relationship.
     */
    GRANDCHILD,

    /**
     * Represents a grandparent relationship.
     */
    GRANDPARENT,

    /**
     * Represents another type of family relationship not covered by the predefined values.
     */
    OTHER
}