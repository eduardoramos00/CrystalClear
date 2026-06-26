package pt.ipp.isep.dei.controller;

import pt.ipp.isep.dei.domain.complaint.Complaint;
import pt.ipp.isep.dei.domain.mandate.Mandate;
import pt.ipp.isep.dei.domain.user.Citizen;
import pt.ipp.isep.dei.domain.user.PoliticalAgent;
import pt.ipp.isep.dei.domain.user.User;
import pt.ipp.isep.dei.dto.ComplaintDTO;
import pt.ipp.isep.dei.repository.ComplaintRepository;
import pt.ipp.isep.dei.repository.UserRepository;
import pt.ipp.isep.dei.service.ComplaintSubmissionService;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Controller for US12 — Submit a Complaint about a Political Agent.
 *
 * <p>Coordinates the open-text lookup of political agents, the retrieval of
 * a chosen agent's mandates, the AC1/BR06 validation performed by
 * {@link ComplaintSubmissionService} and the persistence of the resulting
 * {@link Complaint}.</p>
 */
public class SubmitComplaintController {

    private final ComplaintRepository complaintRepository;
    private final UserRepository userRepository;
    private final ComplaintSubmissionService submissionService;
    private final Citizen currentCitizen;

    /**
     * Creates the controller wiring its collaborators.
     *
     * @param complaintRepository repository where the submitted complaint is stored
     * @param userRepository      user repository used to look up political agents
     * @param submissionService   domain service that validates and assembles the complaint
     * @param currentCitizen      authenticated citizen running this session
     */
    public SubmitComplaintController(ComplaintRepository complaintRepository,
                                     UserRepository userRepository,
                                     ComplaintSubmissionService submissionService,
                                     Citizen currentCitizen) {
        if (complaintRepository == null) {
            throw new IllegalArgumentException("Complaint repository cannot be null.");
        }
        if (userRepository == null) {
            throw new IllegalArgumentException("User repository cannot be null.");
        }
        if (submissionService == null) {
            throw new IllegalArgumentException("Submission service cannot be null.");
        }
        if (currentCitizen == null) {
            throw new IllegalArgumentException("Citizen cannot be null.");
        }
        this.complaintRepository = complaintRepository;
        this.userRepository = userRepository;
        this.submissionService = submissionService;
        this.currentCitizen = currentCitizen;
    }

    /**
     * Returns every registered Political Agent, sorted alphabetically by name,
     * for selection in the UI.
     *
     * @return list of political agents
     */
    public List<PoliticalAgent> getPoliticalAgents() {
        List<PoliticalAgent> agents = new ArrayList<>();
        for (User u : userRepository.findAll()) {
            if (u instanceof PoliticalAgent) {
                agents.add((PoliticalAgent) u);
            }
        }
        agents.sort((a, b) -> a.getName().compareToIgnoreCase(b.getName()));
        return Collections.unmodifiableList(agents);
    }

    /**
     * Returns the mandates of the chosen political agent.
     *
     * @param agent political agent
     * @return unmodifiable list of mandates
     */
    public List<Mandate> getMandatesForAgent(PoliticalAgent agent) {
        if (agent == null) {
            throw new IllegalArgumentException("Political agent cannot be null.");
        }
        return agent.getMandates();
    }

    /**
     * Submits the complaint described by the DTO. AC1 (a referenced mandate
     * must be currently active) and BR06/AC2 (the complaint date must fall
     * within a referenced mandate) are enforced before the complaint is
     * persisted.
     *
     * @param dto complaint input data
     * @return the persisted complaint
     */
    public Complaint submitComplaint(ComplaintDTO dto) {
        Complaint complaint = submissionService.submit(dto, currentCitizen);
        return complaintRepository.save(complaint);
    }
}
