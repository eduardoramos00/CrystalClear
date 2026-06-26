package pt.ipp.isep.dei.ui.console.menu;

import pt.ipp.isep.dei.controller.AuthenticationController;
import pt.ipp.isep.dei.controller.ComplaintAssessmentController;
import pt.ipp.isep.dei.controller.ConsultComplaintsController;
import pt.ipp.isep.dei.controller.ConsultIntegratedSituationController;
import pt.ipp.isep.dei.controller.ValidateDeclarationController;
import pt.ipp.isep.dei.domain.user.EthicsCommitteeMember;
import pt.ipp.isep.dei.domain.user.User;
import pt.ipp.isep.dei.repository.Repositories;
import pt.ipp.isep.dei.repository.UserRepository;
import pt.ipp.isep.dei.service.IntegratedSituationService;
import pt.ipp.isep.dei.ui.console.AssessComplaintUI;
import pt.ipp.isep.dei.ui.console.ConsultComplaintsUI;
import pt.ipp.isep.dei.ui.console.ConsultIntegratedSituationUI;
import pt.ipp.isep.dei.ui.console.ValidateDeclarationUI;
import pt.ipp.isep.dei.ui.console.utils.Utils;

import java.util.ArrayList;
import java.util.List;

/**
 * Console menu for the Ethics Committee Member role. Routes to US08
 * (validate declarations) and US09 (consult integrated situation).
 */
public class EthicsCommitteeUI implements Runnable {

    public EthicsCommitteeUI() {
    }

    @Override
    public void run() {
        AuthenticationController authCtrl = new AuthenticationController();
        String userEmail = authCtrl.getCurrentUserEmail();

        UserRepository userRepo = Repositories.getInstance().getUserRepository();
        User u = userEmail == null ? null : userRepo.findByEmail(userEmail);

        if (!(u instanceof EthicsCommitteeMember)) {
            System.out.println("[ERROR] The logged-in user is not an Ethics Committee Member.");
            return;
        }
        final EthicsCommitteeMember loggedMember = (EthicsCommitteeMember) u;

        List<MenuItem> options = new ArrayList<MenuItem>();
        options.add(new MenuItem("US08: Validate a submitted Declaration of Interests", new Runnable() {
            @Override
            public void run() {
                ValidateDeclarationController ctrl = new ValidateDeclarationController(
                        Repositories.getInstance().getDeclarationOfInterestsRepository(),
                        loggedMember);
                new ValidateDeclarationUI(ctrl).run();
            }
        }));
        options.add(new MenuItem("US09: Consult Integrated Situation of a Political Agent", new Runnable() {
            @Override
            public void run() {
                ConsultIntegratedSituationController ctrl = new ConsultIntegratedSituationController(
                        Repositories.getInstance().getPoliticalAgentRepository(),
                        Repositories.getInstance().getDeclarationOfInterestsRepository(),
                        new IntegratedSituationService());
                new ConsultIntegratedSituationUI(ctrl).run();
            }
        }));
        options.add(new MenuItem("US27: Assess a complaint", new Runnable() {
            @Override
            public void run() {
                ComplaintAssessmentController ctrl = new ComplaintAssessmentController(
                        Repositories.getInstance().getComplaintRepository(),
                        loggedMember);
                new AssessComplaintUI(ctrl).run();
            }
        }));
        options.add(new MenuItem("View submitted citizen complaints (US12 read-only)", new Runnable() {
            @Override
            public void run() {
                ConsultComplaintsController ctrl = new ConsultComplaintsController(
                        Repositories.getInstance().getComplaintRepository(),
                        Repositories.getInstance().getUserRepository());
                new ConsultComplaintsUI(ctrl).run();
            }
        }));

        int option;
        do {
            option = Utils.showAndSelectIndex(options,
                    "\n\n--- ETHICS COMMITTEE MENU (" + loggedMember.getName() + ") ---");
            if (option >= 0 && option < options.size()) {
                options.get(option).run();
            }
        } while (option != -1);
    }
}
