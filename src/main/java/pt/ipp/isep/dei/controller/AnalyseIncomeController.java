package pt.ipp.isep.dei.controller;

import pt.ipp.isep.dei.domain.user.PoliticalAgent;
import pt.ipp.isep.dei.repository.PoliticalAgentRepository;
import pt.ipp.isep.dei.service.IncomeEvolutionService;

import java.time.LocalDate;
import java.util.List;

/**
 * Controller responsible for managing the income evolution analysis (US10).
 * It acts as an intermediary between the UI and the underlying business logic
 * (IncomeEvolutionService) and data access (PoliticalAgentRepository).
 */
public class AnalyseIncomeController {

    private final PoliticalAgentRepository politicalAgentRepo;
    private final IncomeEvolutionService incomeService;

    /**
     * Constructs a new AnalyseIncomeController.
     *
     * @param politicalAgentRepo The repository providing the typed view of political agents.
     * @param incomeService      The service that handles the income evolution business logic.
     */
    public AnalyseIncomeController(PoliticalAgentRepository politicalAgentRepo, IncomeEvolutionService incomeService) {
        this.politicalAgentRepo = politicalAgentRepo;
        this.incomeService = incomeService;
    }

    /**
     * Retrieves a list of all registered Political Agents in the system.
     * This is useful for UI presentation, allowing the user to select an agent.
     *
     * @return A list containing all {@link PoliticalAgent} entities found in the repository.
     */
    public List<PoliticalAgent> getAvailablePoliticalAgents() {
        return politicalAgentRepo.findAll();
    }

    /**
     * Retrieves the income evolution report for a specific political agent within a given timeframe.
     *
     * @param agent     The Political Agent to analyze.
     * @param startDate The start date of the period.
     * @param endDate   The end date of the period.
     * @return A list of strings representing the formatted evolution report.
     * @throws IllegalArgumentException If the start date is chronologically after the end date.
     */
    public List<String> getIncomeEvolution(PoliticalAgent agent, LocalDate startDate, LocalDate endDate) {
        if (startDate.isAfter(endDate)) {
            throw new IllegalArgumentException("The start date cannot be after the end date.");
        }
        return incomeService.generateEvolutionReport(agent, startDate, endDate);
    }

    /**
     * Retrieves the income evolution as structured data points, suitable for
     * graphical presentation (charts/tables) instead of a text report.
     *
     * @param agent     The Political Agent to analyze.
     * @param startDate The start date of the period.
     * @param endDate   The end date of the period.
     * @return one data point per validated declaration in the period
     * @throws IllegalArgumentException If the start date is chronologically after the end date.
     */
    public List<IncomeEvolutionService.EvolutionPoint> getIncomeEvolutionData(
            PoliticalAgent agent, LocalDate startDate, LocalDate endDate) {
        if (startDate.isAfter(endDate)) {
            throw new IllegalArgumentException("The start date cannot be after the end date.");
        }
        return incomeService.computeEvolution(agent, startDate, endDate);
    }
}