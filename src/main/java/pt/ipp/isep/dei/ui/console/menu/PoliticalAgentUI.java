package pt.ipp.isep.dei.ui.console.menu;

import pt.ipp.isep.dei.controller.AuthenticationController;
import pt.ipp.isep.dei.controller.ConsultDeclarationController;
import pt.ipp.isep.dei.controller.ListInstitutionsController;
import pt.ipp.isep.dei.controller.SubmitDeclarationController;
import pt.ipp.isep.dei.domain.user.PoliticalAgent;
import pt.ipp.isep.dei.domain.user.User;
import pt.ipp.isep.dei.repository.Repositories;
import pt.ipp.isep.dei.repository.UserRepository;
import pt.ipp.isep.dei.ui.console.ConsultDeclarationUI;
import pt.ipp.isep.dei.ui.console.ListInstitutionsUI;
import pt.ipp.isep.dei.ui.console.SubmitDeclarationUI;
import pt.ipp.isep.dei.ui.console.utils.Utils;
import pt.ipp.isep.dei.service.LocationService;

import java.util.ArrayList;
import java.util.List;

public class PoliticalAgentUI implements Runnable {

    public PoliticalAgentUI() {
        // Empty constructor
    }

    public void run() {
        AuthenticationController authCtrl = new AuthenticationController();
        String userEmail = authCtrl.getCurrentUserEmail();

        UserRepository userRepo = Repositories.getInstance().getUserRepository();
        User u = userRepo.findByEmail(userEmail);

        if (!(u instanceof PoliticalAgent)) {
            System.out.println("[ERROR] The logged-in user is not a Political Agent.");
            return;
        }

        final PoliticalAgent loggedAgent = (PoliticalAgent) u;

        List<MenuItem> options = new ArrayList<>();

        options.add(new MenuItem("List Registered Institutions", new Runnable() {
            @Override
            public void run() {
                ListInstitutionsController ctrl03 = new ListInstitutionsController(
                        Repositories.getInstance().getInstitutionRepository());
                new ListInstitutionsUI(ctrl03).run();
            }
        }));

        options.add(new MenuItem("Submit a New Declaration of Interests", new Runnable() {
            @Override
            public void run() {
                LocationService locationService = new LocationService(
                        Repositories.getInstance().getMunicipalityRepository(),
                        Repositories.getInstance().getParishRepository()
                );
                SubmitDeclarationController ctrl06 = new SubmitDeclarationController(
                        Repositories.getInstance().getInstitutionRepository(),
                        Repositories.getInstance().getFunctionRepository(),
                        Repositories.getInstance().getDeclarationOfInterestsRepository(),
                        loggedAgent,
                        locationService
                );
                new SubmitDeclarationUI(ctrl06).run();
            }
        }));

        options.add(new MenuItem("Consult My Submitted Declarations", new Runnable() {
            @Override
            public void run() {
                ConsultDeclarationController ctrl07 = new ConsultDeclarationController(
                        Repositories.getInstance().getDeclarationOfInterestsRepository(),
                        loggedAgent);
                new ConsultDeclarationUI(ctrl07).run();
            }
        }));

        int option = 0;
        do {
            option = Utils.showAndSelectIndex(options, "\n\n--- POLITICAL AGENT MENU (" + loggedAgent.getName() + ") ---");
            if ((option >= 0) && (option < options.size())) {
                options.get(option).run();
            }
        } while (option != -1);
    }
}