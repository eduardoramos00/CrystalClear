package pt.ipp.isep.dei.ui.console.menu;

import pt.ipp.isep.dei.controller.AuthenticationController;
import pt.ipp.isep.dei.controller.ConsultPropertiesController;
import pt.ipp.isep.dei.controller.SubmitComplaintController;
import pt.ipp.isep.dei.domain.user.Citizen;
import pt.ipp.isep.dei.domain.user.User;
import pt.ipp.isep.dei.repository.Repositories;
import pt.ipp.isep.dei.repository.UserRepository;
import pt.ipp.isep.dei.service.ComplaintSubmissionService;
import pt.ipp.isep.dei.ui.console.ConsultPropertiesUI;
import pt.ipp.isep.dei.ui.console.SubmitComplaintUI;
import pt.ipp.isep.dei.ui.console.utils.Utils;

import java.util.ArrayList;
import java.util.List;

/**
 * Console menu for the Citizen role.
 * Allows citizens to submit complaints and consult real estate properties.
 */
public class CitizenUI implements Runnable {

    public CitizenUI() {
        // Empty constructor
    }

    @Override
    public void run() {
        AuthenticationController authCtrl = new AuthenticationController();
        String userEmail = authCtrl.getCurrentUserEmail();

        if (userEmail == null) {
            System.out.println("[ERROR] No user is currently logged in.");
            return;
        }

        UserRepository userRepo = Repositories.getInstance().getUserRepository();
        User u = userRepo.findByEmail(userEmail);

        if (!(u instanceof Citizen)) {
            System.out.println("[ERROR] The logged-in user is not a Citizen.");
            return;
        }

        final Citizen loggedCitizen = (Citizen) u;

        List<MenuItem> options = new ArrayList<>();

        options.add(new MenuItem("Submit a Complaint About a Political Agent", new Runnable() {
            @Override
            public void run() {
                SubmitComplaintController ctrl = new SubmitComplaintController(
                        Repositories.getInstance().getComplaintRepository(),
                        Repositories.getInstance().getUserRepository(),
                        new ComplaintSubmissionService(),
                        loggedCitizen);
                new SubmitComplaintUI(ctrl).run();
            }
        }));

        options.add(new MenuItem("Consult Real Estate Properties of a Political Agent", new Runnable() {
            @Override
            public void run() {
                ConsultPropertiesController ctrl11 = new ConsultPropertiesController(
                        Repositories.getInstance().getDeclarationOfInterestsRepository(),
                        Repositories.getInstance().getPoliticalAgentRepository()
                );
                new ConsultPropertiesUI(ctrl11).run();
            }
        }));

        int option;
        do {
            option = Utils.showAndSelectIndex(options,
                    "\n\n--- CITIZEN MENU (" + loggedCitizen.getName() + ") ---");
            if (option >= 0 && option < options.size()) {
                options.get(option).run();
            }
        } while (option != -1);
    }
}