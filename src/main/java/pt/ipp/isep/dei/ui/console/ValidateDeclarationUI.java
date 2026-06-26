package pt.ipp.isep.dei.ui.console;

import pt.ipp.isep.dei.controller.ValidateDeclarationController;
import pt.ipp.isep.dei.domain.declaration.item.*;
import pt.ipp.isep.dei.domain.declaration.section.*;
import pt.ipp.isep.dei.domain.declaration.item.Item;
import pt.ipp.isep.dei.domain.declaration.*;
import pt.ipp.isep.dei.dto.DeclarationCommentDTO;
import pt.ipp.isep.dei.dto.ValidationResultDTO;

import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class ValidateDeclarationUI {

    private ValidateDeclarationController controller;
    private Scanner scanner;

    public ValidateDeclarationUI(ValidateDeclarationController controller) {
        this.controller = controller;
        this.scanner    = new Scanner(System.in);
    }

    public void run() {
        System.out.println("\n========================================");
        System.out.println("  Validate Declaration of Interests");
        System.out.println("========================================");

        List<DeclarationOfInterests> submetidas = controller.getSubmittedDeclarations();

        if (submetidas.isEmpty()) {
            System.out.println("There are no submitted declarations to validate.");
            return;
        }

        System.out.println("\nDeclarations available for validation:");
        for (int i = 0; i < submetidas.size(); i++) {
            DeclarationOfInterests d = submetidas.get(i);
            System.out.println("  " + (i + 1) + " - "
                    + d.getDeclarationType()
                    + " | Year: "   + d.getReferenceYear()
                    + " | Date: "   + d.getSubmissionDate()
                    + " | Status: " + d.getStatus());
        }

        int escolha = readInt("Select declaration (number): ") - 1;

        DeclarationOfInterests declaracao;
        try {
            declaracao = controller.getDeclarationDetails(escolha);
        } catch (IllegalArgumentException e) {
            System.out.println("[ERROR] " + e.getMessage());
            return;
        }

        // FIX 1: mostrarDetalhes agora inclui a HouseholdSection
        mostrarDetalhes(declaracao);

        System.out.println("\nDecision:");
        System.out.println("  1 - Validate as CORRECT");
        System.out.println("  2 - Validate as INCORRECT (with comments)");
        int decisao = readInt("Number: ");

        ValidationResultDTO resultado;

        if (decisao == 1) {
            try {
                resultado = controller.validateAsCorrect();
            } catch (Exception e) {
                System.out.println("[ERROR] " + e.getMessage());
                return;
            }
        } else {
            List<DeclarationCommentDTO> comentarios = recolherComentarios(declaracao);

            if (comentarios.isEmpty()) {
                System.out.println("[ERROR] At least one comment is required to reject the declaration.");
                return;
            }

            System.out.print("\nConfirm rejection with "
                    + comentarios.size() + " comment(s)? (yes/no): ");
            String conf = scanner.nextLine().trim().toLowerCase();
            if (!conf.equals("yes") && !conf.equals("y")) {
                System.out.println("Rejection cancelled.");
                return;
            }

            try {
                resultado = controller.validateAsIncorrect(comentarios);
            } catch (Exception e) {
                System.out.println("[ERROR] " + e.getMessage());
                return;
            }

            mostrarResumoComComentarios(declaracao);
        }

        System.out.println("\n========================================");
        System.out.println("  VALIDATION RESULT");
        System.out.println("========================================");
        System.out.println(resultado);
    }

    // =========================================================
    // Mostrar detalhes — FIX 1: adicionada HouseholdSection
    // =========================================================

    private void mostrarDetalhes(DeclarationOfInterests d) {
        System.out.println("\n========================================");
        System.out.println("  DECLARATION DETAILS");
        System.out.println("========================================");
        System.out.println("Type   : " + d.getDeclarationType());
        System.out.println("Year   : " + d.getReferenceYear());
        System.out.println("Date   : " + d.getSubmissionDate());
        System.out.println("Status : " + d.getStatus());

        mostrarSeccao("Professional Positions",  d.getProfessionalPositionSection());
        mostrarSeccao("Income",                  d.getIncomeSection());
        mostrarSeccao("Assets",                  d.getAssetSection());
        mostrarSeccao("Business Participations", d.getBusinessParticipationSection());
        mostrarSeccao("Household",               d.getHouseholdSection()); // FIX 1
        System.out.println("========================================");
    }

    private void mostrarSeccao(String nome, Section seccao) {
        System.out.println("\n-- " + nome + " --");
        if (seccao == null) {
            System.out.println("  (empty section)");
            return;
        }
        List<Item> items = getItemsDaSeccao(seccao);
        if (items.isEmpty()) {
            System.out.println("  (no items)");
        } else {
            for (int i = 0; i < items.size(); i++) {
                System.out.println("  Item " + (i + 1) + ": " + items.get(i));
            }
        }
    }

    // =========================================================
    // Mostrar resumo com comentários — FIX 1: adicionada Household
    // =========================================================

    private void mostrarResumoComComentarios(DeclarationOfInterests d) {
        System.out.println("\n========================================");
        System.out.println("  COMMENTED DECLARATION");
        System.out.println("========================================");
        System.out.println("Type   : " + d.getDeclarationType());
        System.out.println("Year   : " + d.getReferenceYear());
        System.out.println("Status : " + d.getStatus());

        mostrarSeccaoComComentarios("Professional Positions",
                d.getProfessionalPositionSection(), d.getComments());
        mostrarSeccaoComComentarios("Income",
                d.getIncomeSection(), d.getComments());
        mostrarSeccaoComComentarios("Assets",
                d.getAssetSection(), d.getComments());
        mostrarSeccaoComComentarios("Business Participations",
                d.getBusinessParticipationSection(), d.getComments());
        mostrarSeccaoComComentarios("Household",               // FIX 1
                d.getHouseholdSection(), d.getComments());

        System.out.println("========================================");
    }

    private void mostrarSeccaoComComentarios(String nome, Section seccao,
                                             List<DeclarationComment> todosComentarios) {
        System.out.println("\n-- " + nome + " --");

        if (seccao == null) {
            System.out.println("  (empty section)");
            return;
        }

        for (int i = 0; i < todosComentarios.size(); i++) {
            DeclarationComment c = todosComentarios.get(i);
            if (c.getTargetSection() == seccao) {
                System.out.println("  [SECTION COMMENT] " + c.getText()
                        + " — " + c.getAuthor().getName());
            }
        }

        List<Item> items = getItemsDaSeccao(seccao);
        if (items.isEmpty()) {
            System.out.println("  (no items)");
        } else {
            for (int i = 0; i < items.size(); i++) {
                Item item = items.get(i);
                System.out.println("  Item " + (i + 1) + ": " + item);
                for (int j = 0; j < todosComentarios.size(); j++) {
                    DeclarationComment c = todosComentarios.get(j);
                    if (c.getTargetItem() == item) {
                        System.out.println("    [ITEM COMMENT] " + c.getText()
                                + " — " + c.getAuthor().getName());
                    }
                }
            }
        }
    }

    // =========================================================
    // Recolher comentários
    // =========================================================

    private List<DeclarationCommentDTO> recolherComentarios(DeclarationOfInterests declaracao) {
        List<DeclarationCommentDTO> lista = new ArrayList<DeclarationCommentDTO>();

        System.out.println("\nAdd comments about the inconsistencies found.");
        System.out.println("At least one comment is required.");

        boolean continuar = true;
        while (continuar) {
            System.out.println("Comment on:");
            System.out.println("  1 - An entire section");
            System.out.println("  2 - A specific item");
            int tipo = readInt("Number: ");

            try {
                if (tipo == 1) {
                    Section seccao = selecionarSeccao(declaracao);
                    String text = readNonEmpty("Comment text: ");
                    lista.add(new DeclarationCommentDTO(seccao, null, text));
                } else {
                    Item item = selecionarItem(declaracao);
                    String text = readNonEmpty("Comment text: ");
                    lista.add(new DeclarationCommentDTO(null, item, text));
                }
                System.out.println("Comment added.");
            } catch (Exception e) {
                System.out.println("[ERROR] " + e.getMessage());
            }

            System.out.print("Add another comment? (yes/no): ");
            String resposta = scanner.nextLine().trim().toLowerCase();
            continuar = resposta.equals("yes") || resposta.equals("y");
        }

        return lista;
    }

    // FIX 2: selecionarSeccao agora inclui HouseholdSection
    private Section selecionarSeccao(DeclarationOfInterests d) {
        List<Section> seccoes = new ArrayList<Section>();
        seccoes.add(d.getProfessionalPositionSection());
        seccoes.add(d.getIncomeSection());
        seccoes.add(d.getAssetSection());
        seccoes.add(d.getBusinessParticipationSection());
        seccoes.add(d.getHouseholdSection()); // FIX 2

        System.out.println("Available sections:");
        for (int i = 0; i < seccoes.size(); i++) {
            System.out.println("  " + (i + 1) + " - "
                    + seccoes.get(i).getClass().getSimpleName());
        }
        int idx = readInt("Select section (number): ") - 1;
        while (idx < 0 || idx >= seccoes.size()) {
            System.out.println("Invalid selection.");
            idx = readInt("Select section (number): ") - 1;
        }
        return seccoes.get(idx);
    }

    // FIX 2: selecionarItem agora inclui FamilyMember da HouseholdSection
    private Item selecionarItem(DeclarationOfInterests d) {
        List<Item> todosItems = new ArrayList<Item>();
        List<String> rotulos  = new ArrayList<String>();

        adicionarItems(todosItems, rotulos, d.getProfessionalPositionSection(), "Position");
        adicionarItems(todosItems, rotulos, d.getIncomeSection(),               "Income");
        adicionarItems(todosItems, rotulos, d.getAssetSection(),                "Asset");
        adicionarItems(todosItems, rotulos, d.getBusinessParticipationSection(),"Participation");
        adicionarItems(todosItems, rotulos, d.getHouseholdSection(),            "Family Member"); // FIX 2

        if (todosItems.isEmpty())
            throw new IllegalStateException("There are no items in the declaration.");

        System.out.println("Available items:");
        for (int i = 0; i < todosItems.size(); i++) {
            System.out.println("  " + (i + 1)
                    + " - [" + rotulos.get(i) + "] " + todosItems.get(i));
        }
        int idx = readInt("Select item (number): ") - 1;
        while (idx < 0 || idx >= todosItems.size()) {
            System.out.println("Invalid selection.");
            idx = readInt("Select item (number): ") - 1;
        }
        return todosItems.get(idx);
    }

    private void adicionarItems(List<Item> dest, List<String> rotulos,
                                Section seccao, String rotulo) {
        if (seccao == null) return;
        List<Item> items = getItemsDaSeccao(seccao);
        for (int i = 0; i < items.size(); i++) {
            dest.add(items.get(i));
            rotulos.add(rotulo);
        }
    }

    // FIX 2: getItemsDaSeccao agora trata HouseholdSection
    private List<Item> getItemsDaSeccao(Section seccao) {
        List<Item> items = new ArrayList<Item>();
        if (seccao instanceof ProfessionalPositionSection) {
            List<ProfessionalPositionItem> l =
                    ((ProfessionalPositionSection) seccao).getItems();
            for (int i = 0; i < l.size(); i++) items.add(l.get(i));
        } else if (seccao instanceof IncomeSection) {
            List<IncomeItem> l = ((IncomeSection) seccao).getItems();
            for (int i = 0; i < l.size(); i++) items.add(l.get(i));
        } else if (seccao instanceof AssetSection) {
            List<pt.ipp.isep.dei.domain.declaration.item.AssetItem> l =
                    ((AssetSection) seccao).getItems();
            for (int i = 0; i < l.size(); i++) items.add(l.get(i));
        } else if (seccao instanceof BusinessParticipationSection) {
            List<BusinessParticipationItem> l =
                    ((BusinessParticipationSection) seccao).getItems();
            for (int i = 0; i < l.size(); i++) items.add(l.get(i));
        } else if (seccao instanceof HouseholdSection) {         // FIX 2
            List<FamilyMember> l = ((HouseholdSection) seccao).getItems();
            for (int i = 0; i < l.size(); i++) items.add(l.get(i));
        }
        return items;
    }

    // Input helpers

    private int readInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            try {
                return Integer.parseInt(scanner.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("Enter a valid integer number.");
            }
        }
    }

    private String readNonEmpty(String prompt) {
        while (true) {
            System.out.print(prompt);
            String valor = scanner.nextLine().trim();
            if (!valor.isEmpty()) return valor;
            System.out.println("This field cannot be blank.");
        }
    }
}