package pt.ipp.isep.dei.repository;

import pt.ipp.isep.dei.domain.declaration.DeclarationOfInterests;
import pt.ipp.isep.dei.domain.enums.DeclarationStatus;
import pt.ipp.isep.dei.domain.user.PoliticalAgent;

import java.io.Serial;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * Repository for managing declarations of interests.
 */
public class DeclarationOfInterestsRepository implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private List<DeclarationOfInterests> declarationList = new ArrayList<DeclarationOfInterests>();

    /**
     * Saves a declaration.
     *
     * @param declaration declaration to save
     */
    public void save(DeclarationOfInterests declaration) {
        if (declaration == null) {
            throw new IllegalArgumentException("The declaration cannot be null.");
        }
        declarationList.add(declaration);
    }

    /**
     * Gets all declarations.
     *
     * @return list of declarations
     */
    public List<DeclarationOfInterests> findAll() {
        return declarationList;
    }

    /** US08: returns only declarations with the given status */

    /**
     * Finds declarations by status.
     *
     * @param status declaration status
     * @return list of declarations with the given status
     */
    public List<DeclarationOfInterests> findByStatus(DeclarationStatus status) {
        List<DeclarationOfInterests> result = new ArrayList<DeclarationOfInterests>();
        for (DeclarationOfInterests declarationOfInterests : declarationList) {
            if (declarationOfInterests.getStatus() == status) {
                result.add(declarationOfInterests);
            }
        }
        return result;
    }

    /** US08: returns the declaration at the given index in the full list */

    /**
     * Finds a declaration by index.
     *
     * @param index declaration index
     * @return declaration at the given index
     */
    public DeclarationOfInterests findByIndex(int index) {
        if (index < 0 || index >= declarationList.size())
            throw new IllegalArgumentException("Invalid index: " + index);
        return declarationList.get(index);
    }

    /**
     * US09: returns all declarations submitted by the given political agent
     * that have been deemed VALIDATED by the Ethics Committee.
     *
     * @param agent political agent whose validated declarations are required
     * @return validated declarations submitted by {@code agent}
     */
    public List<DeclarationOfInterests> findValidatedByAgent(PoliticalAgent agent) {
        if (agent == null) {
            throw new IllegalArgumentException("The political agent cannot be null.");
        }
        List<DeclarationOfInterests> result = new ArrayList<DeclarationOfInterests>();
        for (DeclarationOfInterests d : declarationList) {
            if (d.getStatus() == DeclarationStatus.VALIDATED
                    && agent.equals(d.getSubmittedBy())) {
                result.add(d);
            }
        }
        return result;
    }

    /**
     * Returns every declaration submitted by the given political agent,
     * regardless of its current status. Used by the Journalist public-view
     * consultation to display the full declarations timeline (so that the
     * reader can tell which declarations are validated, pending or rejected).
     *
     * @param agent political agent whose declarations are required
     * @return declarations submitted by {@code agent}, in insertion order
     */
    public List<DeclarationOfInterests> findByAgent(PoliticalAgent agent) {
        if (agent == null) {
            throw new IllegalArgumentException("The political agent cannot be null.");
        }
        List<DeclarationOfInterests> result = new ArrayList<DeclarationOfInterests>();
        for (DeclarationOfInterests d : declarationList) {
            if (agent.equals(d.getSubmittedBy())) {
                result.add(d);
            }
        }
        return result;
    }
}