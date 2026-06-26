package pt.ipp.isep.dei.service;

import pt.ipp.isep.dei.domain.declaration.DeclarationOfInterests;
import pt.ipp.isep.dei.domain.enums.DeclarationStatus;
import pt.ipp.isep.dei.domain.user.PoliticalAgent;
import pt.ipp.isep.dei.dto.DeclarationSummaryDTO;
import pt.ipp.isep.dei.repository.DeclarationOfInterestsRepository;

import java.util.ArrayList;
import java.util.List;

/**
 * US07 — Consult a previously submitted Declaration of Interests.
 *
 * <p>Acceptance Criteria:
 * <ul>
 *     <li>AC1: if no declarations have been submitted, the caller can detect
 *     it via an empty result list.</li>
 *     <li>AC2: a declaration that is still being assessed (status
 *     {@link DeclarationStatus#SUBMITTED}) is included in the result with its
 *     status preserved on the DTO.</li>
 * </ul>
 *
 * <p>A "submitted" declaration is any declaration whose status is not
 * {@link DeclarationStatus#DRAFT} (a Draft has never reached the Ethics
 * Committee). Drafts are therefore filtered out, while SUBMITTED, VALIDATED
 * and REJECTED ones are returned.
 */
public class ConsultDeclarationService {

    private final DeclarationOfInterestsRepository declarationRepository;

    /**
     * Creates the service.
     *
     * @param declarationRepository repository of declarations (not null)
     */
    public ConsultDeclarationService(DeclarationOfInterestsRepository declarationRepository) {
        if (declarationRepository == null) {
            throw new IllegalArgumentException("Declaration repository cannot be null.");
        }
        this.declarationRepository = declarationRepository;
    }

    /**
     * Returns all declarations submitted by the agent that are not in DRAFT state.
     *
     * @param agent the political agent making the request
     * @return declarations submitted by {@code agent} (status != DRAFT), in
     *         insertion order. Empty list means no submissions yet (AC1).
     */
    public List<DeclarationOfInterests> listSubmittedDeclarations(PoliticalAgent agent) {
        if (agent == null) {
            throw new IllegalArgumentException("The political agent cannot be null.");
        }
        List<DeclarationOfInterests> result = new ArrayList<>();
        for (DeclarationOfInterests d : declarationRepository.findByAgent(agent)) {
            if (d.getStatus() != DeclarationStatus.DRAFT) {
                result.add(d);
            }
        }
        return result;
    }

    /**
     * Builds a presentation-friendly snapshot of one of the agent's submitted
     * declarations. Verifies authorship to prevent cross-agent consultation.
     * Includes all five sections: positions, incomes, assets, participations,
     * and household family members (AC1 — Sprint 3).
     *
     * @param agent       the political agent requesting the detail
     * @param declaration the declaration to materialise
     * @return the declaration summary
     */
    public DeclarationSummaryDTO getDeclarationDetail(PoliticalAgent agent, DeclarationOfInterests declaration) {
        if (agent == null) throw new IllegalArgumentException("The political agent cannot be null.");
        if (declaration == null) throw new IllegalArgumentException("The declaration cannot be null.");
        if (declaration.getStatus() == DeclarationStatus.DRAFT) {
            throw new IllegalStateException("A draft declaration has not been submitted yet.");
        }
        if (!agent.equals(declaration.getSubmittedBy())) {
            throw new IllegalStateException("The declaration was not submitted by this political agent.");
        }
        return new DeclarationSummaryDTO(
                declaration.getDeclarationType(),
                declaration.getReferenceYear(),
                declaration.getSubmissionDate(),
                declaration.getStatus(),
                declaration.getProfessionalPositionSection().getItems(),
                declaration.getIncomeSection().getItems(),
                declaration.getAssetSection().getItems(),
                declaration.getBusinessParticipationSection().getItems(),
                declaration.getHouseholdSection().getItems());
    }
}