package pt.ipp.isep.dei.controller;

import pt.ipp.isep.dei.domain.declaration.DeclarationOfInterests;
import pt.ipp.isep.dei.domain.user.PoliticalAgent;
import pt.ipp.isep.dei.dto.DeclarationSummaryDTO;
import pt.ipp.isep.dei.repository.DeclarationOfInterestsRepository;
import pt.ipp.isep.dei.service.ConsultDeclarationService;

import java.util.List;

/**
 * Controller for US07 — Consult a previously submitted Declaration of Interests.
 */
public class ConsultDeclarationController {

    private final ConsultDeclarationService service;
    private final PoliticalAgent currentAgent;

    /**
     * Convenience constructor that builds the underlying service from the
     * supplied repository.
     *
     * @param repository   repository of declarations of interests
     * @param currentAgent political agent making the consultation
     */
    public ConsultDeclarationController(DeclarationOfInterestsRepository repository,
                                        PoliticalAgent currentAgent) {
        if (currentAgent == null) {
            throw new IllegalArgumentException("The political agent cannot be null.");
        }
        this.service = new ConsultDeclarationService(repository);
        this.currentAgent = currentAgent;
    }

    /**
     * Constructor used for testing: allows injecting a pre-built service.
     *
     * @param service      the {@link ConsultDeclarationService} collaborator (not null)
     * @param currentAgent political agent making the consultation (not null)
     */
    public ConsultDeclarationController(ConsultDeclarationService service,
                                        PoliticalAgent currentAgent) {
        if (service == null) throw new IllegalArgumentException("Service cannot be null.");
        if (currentAgent == null) throw new IllegalArgumentException("The political agent cannot be null.");
        this.service = service;
        this.currentAgent = currentAgent;
    }

    /**
     * @return the declarations of the current agent that have been submitted
     *         (status different from DRAFT), in insertion order.
     */
    public List<DeclarationOfInterests> listSubmittedDeclarations() {
        return service.listSubmittedDeclarations(currentAgent);
    }

    /**
     * Builds the read-only summary of a previously submitted declaration.
     *
     * @param declaration declaration to materialise
     * @return populated {@link DeclarationSummaryDTO}
     */
    public DeclarationSummaryDTO getDeclarationDetail(DeclarationOfInterests declaration) {
        return service.getDeclarationDetail(currentAgent, declaration);
    }
}
