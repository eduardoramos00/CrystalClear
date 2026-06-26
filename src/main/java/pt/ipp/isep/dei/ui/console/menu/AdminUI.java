package pt.ipp.isep.dei.ui.console.menu;

import pt.ipp.isep.dei.controller.AuthenticationController;
import pt.ipp.isep.dei.controller.ExportDeclarationDatasetController;
import pt.ipp.isep.dei.controller.ExportHoldingsDatasetController;
import pt.ipp.isep.dei.controller.RegisterFunctionController;
import pt.ipp.isep.dei.controller.RegisterInstitutionController;
import pt.ipp.isep.dei.domain.user.Administrator;
import pt.ipp.isep.dei.domain.user.User;
import pt.ipp.isep.dei.repository.Repositories;
import pt.ipp.isep.dei.repository.UserRepository;
import pt.ipp.isep.dei.service.ExportDeclarationDatasetService;
import pt.ipp.isep.dei.service.ExportHoldingsDatasetService;
import pt.ipp.isep.dei.ui.console.*;
import pt.ipp.isep.dei.ui.console.utils.Utils;
import pt.ipp.isep.dei.service.LocationService;

import java.util.ArrayList;
import java.util.List;

/**
 * Console menu for the Administrator role.
 * Allows the administration of institutions, functions, registration requests, and dataset exports.
 */
public class AdminUI implements Runnable {

    public AdminUI() {
        // Empty constructor
    }

    public void run() {
        AuthenticationController authCtrl = new AuthenticationController();
        String userEmail = authCtrl.getCurrentUserEmail();

        if (userEmail == null) {
            System.out.println("[ERROR] No user is currently logged in.");
            return;
        }

        UserRepository userRepo = Repositories.getInstance().getUserRepository();
        User u = userRepo.findByEmail(userEmail);

        if (!(u instanceof Administrator)) {
            System.out.println("[ERROR] The logged-in user is not an Administrator.");
            return;
        }

        final Administrator loggedAdmin = (Administrator) u;

        List<MenuItem> options = new ArrayList<>();

        options.add(new MenuItem("Review Pending Registration Requests", new ReviewRequestUI()));

        options.add(new MenuItem("Register a New Institution", new Runnable() {
            @Override
            public void run() {
                LocationService locationService = new LocationService(
                        Repositories.getInstance().getMunicipalityRepository(),
                        Repositories.getInstance().getParishRepository()
                );
                RegisterInstitutionController ctrl = new RegisterInstitutionController(
                        Repositories.getInstance().getInstitutionRepository(),
                        locationService
                );
                new RegisterInstitutionUI(ctrl).run();
            }
        }));

        options.add(new MenuItem("Register a New Function", new Runnable() {
            @Override
            public void run() {
                RegisterFunctionController ctrl = new RegisterFunctionController(
                        Repositories.getInstance().getFunctionRepository());
                new RegisterFunctionUI(ctrl).run();
            }
        }));

        options.add(new MenuItem("Export Declaration Dataset to CSV", new Runnable() {
            @Override
            public void run() {
                ExportDeclarationDatasetController ctrl = new ExportDeclarationDatasetController(
                        Repositories.getInstance().getDeclarationOfInterestsRepository(),
                        new ExportDeclarationDatasetService());
                new ExportDeclarationDatasetUI(ctrl).run();
            }
        }));

        options.add(new MenuItem("Export Holdings Dataset to CSV", new Runnable() {
            @Override
            public void run() {
                ExportHoldingsDatasetController ctrl = new ExportHoldingsDatasetController(
                        Repositories.getInstance().getDeclarationOfInterestsRepository(),
                        new ExportHoldingsDatasetService());
                new ExportHoldingsDatasetUI(ctrl).run();
            }
        }));

        options.add(new MenuItem("US37: Export Family Network (Entities & Relationships CSV)",
                new ExportFamilyNetworkUI()));


        int option = 0;
        do {
            option = Utils.showAndSelectIndex(options, "\n\n--- ADMINISTRATOR MENU (" + loggedAdmin.getName() + ") ---");

            if ((option >= 0) && (option < options.size())) {
                options.get(option).run();
            }
        } while (option != -1);
    }
}