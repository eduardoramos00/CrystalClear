package pt.ipp.isep.dei;

import pt.ipp.isep.dei.repository.PersistenceManager;
import pt.ipp.isep.dei.repository.Repositories;
import pt.ipp.isep.dei.ui.console.menu.MainMenuUI;

public class Main {

    public static void main(String[] args) {

        // ── Arranque: carregar estado guardado ou inicializar de raiz
        Repositories saved = PersistenceManager.load();
        if (saved != null) {
            Repositories.setInstance(saved);
            // AuthFacade é transient — precisa de ser recriado
            saved.getAuthenticationRepository()
                    .reinitialize(saved.getUserRepository());
        } else {
            new Bootstrap().run();
        }

        // ── Guardar estado ao fechar a aplicação
        Runtime.getRuntime().addShutdownHook(new Thread(() ->
                PersistenceManager.save(Repositories.getInstance())));

        // ── Arrancar a UI
        try {
            new MainMenuUI().run();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}