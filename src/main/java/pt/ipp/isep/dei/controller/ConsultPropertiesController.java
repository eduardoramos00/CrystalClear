package pt.ipp.isep.dei.controller;

import pt.ipp.isep.dei.domain.declaration.DeclarationOfInterests;
import pt.ipp.isep.dei.domain.declaration.item.AssetItem;
import pt.ipp.isep.dei.domain.declaration.item.RealEstate;
import pt.ipp.isep.dei.domain.enums.DeclarationStatus;
import pt.ipp.isep.dei.domain.user.PoliticalAgent;
import pt.ipp.isep.dei.repository.DeclarationOfInterestsRepository;
import pt.ipp.isep.dei.repository.PoliticalAgentRepository;
import pt.isep.lei.esoft.auth.mappers.dto.UserRoleDTO;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Controller responsible for consulting the real estate properties of a Political Agent (US11).
 * It handles data retrieval and enforces privacy rules by dynamically omitting sensitive
 * data (like the exact address) depending on the role of the logged-in user.
 */
public class ConsultPropertiesController {

    private final DeclarationOfInterestsRepository declarationRepo;
    private final PoliticalAgentRepository politicalAgentRepo;
    private final AuthenticationController authCtrl;

    /**
     * Constructs a new ConsultPropertiesController.
     *
     * @param declarationRepo    The repository containing all declarations of interests.
     * @param politicalAgentRepo The repository providing the typed view of political agents.
     */
    public ConsultPropertiesController(DeclarationOfInterestsRepository declarationRepo, PoliticalAgentRepository politicalAgentRepo) {
        this.declarationRepo = declarationRepo;
        this.politicalAgentRepo = politicalAgentRepo;
        this.authCtrl = new AuthenticationController();
    }

    /**
     * Retrieves a list of all registered Political Agents in the system.
     *
     * @return A list containing all {@link PoliticalAgent} entities found in the repository.
     */
    public List<PoliticalAgent> getAvailablePoliticalAgents() {
        return politicalAgentRepo.findAll();
    }

    /**
     * Retrieves the real estate properties declared by a specific political agent up to a given date.
     * This method enforces the privacy rule (AC1/BR20): Citizens receive omitted data,
     * while Journalists receive the full details including the address.
     *
     * @param agent        The Political Agent whose properties are being consulted.
     * @param specificDate The maximum date to consider for submitted declarations.
     * @return A list of formatted strings representing the properties, tailored to the user's role.
     */
    public List<String> getAgentPropertiesOnDate(PoliticalAgent agent, LocalDate specificDate) {

        List<String> formattedProperties = new ArrayList<>();

        // Determine if the logged-in user is a Journalist (has full access)
        List<UserRoleDTO> roles = authCtrl.getUserRoles();
        boolean isJournalist = false;

        if (roles != null && !roles.isEmpty()) {
            isJournalist = roles.get(0).getDescription().equals(AuthenticationController.ROLE_JOURNALIST);
        }

        for (DeclarationOfInterests decl : declarationRepo.findAll()) {

            if (decl.getSubmittedBy().equals(agent) &&
                    decl.getStatus() == DeclarationStatus.VALIDATED &&
                    decl.getSubmissionDate() != null &&
                    !decl.getSubmissionDate().isAfter(specificDate)) {

                if (decl.getAssetSection() != null) {
                    for (AssetItem item : decl.getAssetSection().getItems()) {
                        if (item instanceof RealEstate) {
                            RealEstate re = (RealEstate) item;
                            String propertyText;

                            if (isJournalist) {
                                // Full details for Journalists
                                propertyText = String.format("Property: %s | Address: %s | Parish: %s | Municipality: %s | Value: %,.2f EUR",
                                        re.getDescription(), re.getAddress(), re.getParish().getName(), re.getMunicipality().getName(), re.getEstimatedValue().getAmount());
                            } else {
                                // Omitted details for Citizens (No Address)
                                propertyText = String.format("Property: %s | Parish: %s | Municipality: %s | Value: %,.2f EUR",
                                        re.getDescription(), re.getParish().getName(), re.getMunicipality().getName(), re.getEstimatedValue().getAmount());
                            }
                            formattedProperties.add(propertyText);
                        }
                    }
                }
            }
        }
        return formattedProperties;
    }
}