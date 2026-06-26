package pt.ipp.isep.dei.controller;

import pt.ipp.isep.dei.domain.declaration.DeclarationOfInterests;
import pt.ipp.isep.dei.domain.user.PoliticalAgent;
import pt.ipp.isep.dei.dto.IntegratedSituationDTO;
import pt.ipp.isep.dei.repository.DeclarationOfInterestsRepository;
import pt.ipp.isep.dei.repository.PoliticalAgentRepository;
import pt.ipp.isep.dei.service.IntegratedSituationService;

import java.time.LocalDate;
import java.util.List;

/**
 * Controller for US09 — Consult the Integrated Situation of a Political
 * Agent on a given date. Coordinates the Political Agent lookup, the
 * retrieval of validated declarations and the snapshot generation
 * performed by {@link IntegratedSituationService}.
 */
public class ConsultIntegratedSituationController {

    private final PoliticalAgentRepository politicalAgentRepository;
    private final DeclarationOfInterestsRepository declarationRepository;
    private final IntegratedSituationService service;

    /**
     * Creates the controller wiring the required collaborators.
     *
     * @param politicalAgentRepository repository for political agent lookup
     * @param declarationRepository repository for declarations of interest
     * @param service service that computes the integrated snapshot
     */
    public ConsultIntegratedSituationController(PoliticalAgentRepository politicalAgentRepository,
                                                DeclarationOfInterestsRepository declarationRepository,
                                                IntegratedSituationService service) {
        if (politicalAgentRepository == null) {
            throw new IllegalArgumentException("The political agent repository cannot be null.");
        }
        if (declarationRepository == null) {
            throw new IllegalArgumentException("The declaration repository cannot be null.");
        }
        if (service == null) {
            throw new IllegalArgumentException("The integrated situation service cannot be null.");
        }
        this.politicalAgentRepository = politicalAgentRepository;
        this.declarationRepository = declarationRepository;
        this.service = service;
    }

    /**
     * Lists all registered political agents, sorted alphabetically by name,
     * for selection in the UI.
     *
     * @return list of political agents
     */
    public List<PoliticalAgent> getAvailablePoliticalAgents() {
        List<PoliticalAgent> all = politicalAgentRepository.findAll();
        all = new java.util.ArrayList<>(all);
        all.sort((a, b) -> a.getName().compareToIgnoreCase(b.getName()));
        return all;
    }

    /**
     * Computes the Integrated Situation for the given political agent on
     * {@code referenceDate}. Selecting the agent by national identification
     * number is exposed as a convenience used by the System Sequence
     * Diagram of US09.
     *
     * @param nationalIdNumber agent national identification number
     * @param referenceDate snapshot date
     * @return populated {@link IntegratedSituationDTO}
     */
    public IntegratedSituationDTO getIntegratedSituation(String nationalIdNumber,
                                                         LocalDate referenceDate) {
        if (referenceDate == null) {
            throw new IllegalArgumentException("The reference date cannot be null.");
        }
        PoliticalAgent agent = politicalAgentRepository.findByNationalId(nationalIdNumber);
        if (agent == null) {
            throw new IllegalArgumentException(
                    "No political agent registered with national id " + nationalIdNumber + ".");
        }
        return getIntegratedSituation(agent, referenceDate);
    }

    /**
     * Computes the Integrated Situation for the given political agent on
     * {@code referenceDate}.
     *
     * @param agent selected political agent
     * @param referenceDate snapshot date
     * @return populated {@link IntegratedSituationDTO}
     */
    public IntegratedSituationDTO getIntegratedSituation(PoliticalAgent agent,
                                                         LocalDate referenceDate) {
        if (agent == null) {
            throw new IllegalArgumentException("The political agent cannot be null.");
        }
        if (referenceDate == null) {
            throw new IllegalArgumentException("The reference date cannot be null.");
        }
        List<DeclarationOfInterests> validated =
                declarationRepository.findValidatedByAgent(agent);
        return service.generateSnapshot(agent, validated, referenceDate);
    }

    /**
     * Returns every declaration submitted by the given agent (any status),
     * for use as a transparency timeline (e.g. Journalist public view).
     *
     * @param agent selected political agent
     * @return declarations submitted by {@code agent} in chronological order
     */
    public List<DeclarationOfInterests> getAllDeclarationsByAgent(PoliticalAgent agent) {
        if (agent == null) {
            throw new IllegalArgumentException("The political agent cannot be null.");
        }
        List<DeclarationOfInterests> all =
                new java.util.ArrayList<>(declarationRepository.findByAgent(agent));
        all.sort((a, b) -> {
            LocalDate da = a.getSubmissionDate();
            LocalDate db = b.getSubmissionDate();
            if (da == null && db == null) return 0;
            if (da == null) return 1;
            if (db == null) return -1;
            return da.compareTo(db);
        });
        return all;
    }
}
