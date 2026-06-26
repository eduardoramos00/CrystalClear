package pt.ipp.isep.dei.ui.console.menu;

import pt.ipp.isep.dei.controller.AnalyseIncomeController;
import pt.ipp.isep.dei.controller.AuthenticationController;
import pt.ipp.isep.dei.controller.ConsultPropertiesController;
import pt.ipp.isep.dei.domain.user.Journalist;
import pt.ipp.isep.dei.domain.user.User;
import pt.ipp.isep.dei.repository.Repositories;
import pt.ipp.isep.dei.repository.UserRepository;
import pt.ipp.isep.dei.service.IncomeEvolutionService;
import pt.ipp.isep.dei.ui.console.AnalyseIncomeUI;
import pt.ipp.isep.dei.ui.console.ConsultPropertiesUI;
import pt.ipp.isep.dei.ui.console.utils.Utils;

import java.util.ArrayList;
import java.util.List;

public class JournalistUI implements Runnable {

    private Journalist loggedJournalist;

    public JournalistUI() {
        // Empty constructor
    }

    public void run() {
        AuthenticationController authCtrl = new AuthenticationController();
        String userEmail = authCtrl.getCurrentUserEmail();

        if (userEmail == null) {
            System.out.println("[ERROR] No user is currently logged in.");
            return;
        }

        // Retrieve the Journalist from the Repository to access their name
        UserRepository userRepo = Repositories.getInstance().getUserRepository();
        User u = userRepo.findByEmail(userEmail);

        if (!(u instanceof Journalist)) {
            System.out.println("[ERROR] The logged-in user is not a Journalist.");
            return;
        }

        this.loggedJournalist = (Journalist) u;

        List<MenuItem> options = new ArrayList<>();

        options.add(new MenuItem("Analyze Income Evolution of a Political Agent", new Runnable() {
            @Override
            public void run() {
                IncomeEvolutionService service = new IncomeEvolutionService(Repositories.getInstance().getDeclarationOfInterestsRepository());
                AnalyseIncomeController ctrl10 = new AnalyseIncomeController(Repositories.getInstance().getPoliticalAgentRepository(), service);
                new AnalyseIncomeUI(ctrl10).run();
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

        int option = 0;
        do {
            option = Utils.showAndSelectIndex(options, "\n\n--- JOURNALIST MENU (" + loggedJournalist.getName() + ") ---");
            if ((option >= 0) && (option < options.size())) {
                options.get(option).run();
            }
        } while (option != -1);
    }
}