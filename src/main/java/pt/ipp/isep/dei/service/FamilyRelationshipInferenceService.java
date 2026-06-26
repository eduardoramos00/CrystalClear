package pt.ipp.isep.dei.service;

import pt.ipp.isep.dei.domain.enums.FamilyRelationshipType;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * Pure inference engine for US37 (BR28 / AC1).
 *
 * <p>Takes a list of declared {@link RelationshipRecord}s and returns the full set
 * (declared + inferred, deduplicated) after applying three rules:</p>
 * <ul>
 *   <li><b>Symmetric:</b> SPOUSE(A,B) ⟹ SPOUSE(B,A) ; SIBLING(A,B) ⟹ SIBLING(B,A)</li>
 *   <li><b>Inverse:</b>   CHILD(A,B) ⟹ PARENT(B,A) ; GRANDCHILD(A,B) ⟹ GRANDPARENT(B,A)</li>
 *   <li><b>Transitive:</b> CHILD(A,B) ∧ CHILD(B,C) ⟹ GRANDPARENT(A,C)</li>
 * </ul>
 * <p>No I/O dependencies — fully testable in isolation.</p>
 */
public class FamilyRelationshipInferenceService {

    /**
     * Applies all inference rules to {@code declared} and returns the combined
     * deduplicated list.
     *
     * @param declared the directly declared relationships (must not be null)
     * @return complete list of relationships (declared + inferred), deduplicated
     */
    public List<RelationshipRecord> infer(List<RelationshipRecord> declared) {
        if (declared == null)
            throw new IllegalArgumentException("Declared relationships list cannot be null.");

        Set<RelationshipRecord> result = new LinkedHashSet<>(declared);

        applySymmetric(result);
        applyInverse(result);
        applyTransitive(result);

        return new ArrayList<>(result);
    }

    private void applySymmetric(Set<RelationshipRecord> records) {
        List<RelationshipRecord> toAdd = new ArrayList<>();
        for (RelationshipRecord r : records) {
            if (r.type == FamilyRelationshipType.SPOUSE
                    || r.type == FamilyRelationshipType.SIBLING) {
                toAdd.add(new RelationshipRecord(r.entity2, r.entity1, r.type));
            }
        }
        records.addAll(toAdd);
    }

    private void applyInverse(Set<RelationshipRecord> records) {
        List<RelationshipRecord> toAdd = new ArrayList<>();
        for (RelationshipRecord r : records) {
            if (r.type == FamilyRelationshipType.CHILD) {
                toAdd.add(new RelationshipRecord(r.entity2, r.entity1,
                        FamilyRelationshipType.PARENT));
            } else if (r.type == FamilyRelationshipType.PARENT) {
                toAdd.add(new RelationshipRecord(r.entity2, r.entity1,
                        FamilyRelationshipType.CHILD));
            } else if (r.type == FamilyRelationshipType.GRANDCHILD) {
                toAdd.add(new RelationshipRecord(r.entity2, r.entity1,
                        FamilyRelationshipType.GRANDPARENT));
            } else if (r.type == FamilyRelationshipType.GRANDPARENT) {
                toAdd.add(new RelationshipRecord(r.entity2, r.entity1,
                        FamilyRelationshipType.GRANDCHILD));
            }
        }
        records.addAll(toAdd);
    }

    private void applyTransitive(Set<RelationshipRecord> records) {
        // CHILD(A,B) ∧ CHILD(B,C) ⟹ GRANDPARENT(A,C)
        List<RelationshipRecord> snapshot = new ArrayList<>(records);
        List<RelationshipRecord> toAdd    = new ArrayList<>();
        for (RelationshipRecord r1 : snapshot) {
            if (r1.type != FamilyRelationshipType.CHILD) continue;
            for (RelationshipRecord r2 : snapshot) {
                if (r2.type != FamilyRelationshipType.CHILD) continue;
                if (!r1.entity2.equals(r2.entity1)) continue;
                if (r1.entity1.equals(r2.entity2)) continue; // avoid self-loop
                toAdd.add(new RelationshipRecord(r1.entity1, r2.entity2,
                        FamilyRelationshipType.GRANDPARENT));
                toAdd.add(new RelationshipRecord(r2.entity2, r1.entity1,
                        FamilyRelationshipType.GRANDCHILD));
            }
        }
        records.addAll(toAdd);
    }
}
