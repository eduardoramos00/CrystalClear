package pt.ipp.isep.dei.service;

import pt.ipp.isep.dei.domain.enums.FamilyRelationshipType;

import java.util.Objects;

/**
 * Immutable value object representing a family relationship edge between
 * two entity IDs, used during the US37 inference and export process.
 */
public final class RelationshipRecord {

    public final String entity1;
    public final String entity2;
    public final FamilyRelationshipType type;

    public RelationshipRecord(String entity1, String entity2, FamilyRelationshipType type) {
        this.entity1 = entity1;
        this.entity2 = entity2;
        this.type    = type;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof RelationshipRecord)) return false;
        RelationshipRecord that = (RelationshipRecord) o;
        return Objects.equals(entity1, that.entity1)
                && Objects.equals(entity2, that.entity2)
                && type == that.type;
    }

    @Override
    public int hashCode() {
        return Objects.hash(entity1, entity2, type);
    }

    @Override
    public String toString() {
        return entity1 + " -[" + type + "]-> " + entity2;
    }
}
