package pt.ipp.isep.dei.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import pt.ipp.isep.dei.domain.declaration.DeclarationOfInterests;
import pt.ipp.isep.dei.domain.declaration.item.IncomeItem;
import pt.ipp.isep.dei.domain.enums.DeclarationStatus;
import pt.ipp.isep.dei.domain.enums.IncomeSource;
import pt.ipp.isep.dei.domain.enums.InstitutionType;
import pt.ipp.isep.dei.domain.enums.PoliticalRole;
import pt.ipp.isep.dei.domain.institution.Institution;
import pt.ipp.isep.dei.domain.mandate.Mandate;
import pt.ipp.isep.dei.domain.user.EthicsCommitteeMember;
import pt.ipp.isep.dei.domain.user.PoliticalAgent;
import pt.ipp.isep.dei.domain.utils.Money;
import pt.ipp.isep.dei.repository.DeclarationOfInterestsRepository;
import pt.ipp.isep.dei.repository.Repositories;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class IncomeEvolutionServiceTest {

    private IncomeEvolutionService service;
    private DeclarationOfInterestsRepository repository;
    private PoliticalAgent agent;
    private Mandate mandate;
    private EthicsCommitteeMember validator;

    @BeforeEach
    void setUp() {
        repository = Repositories.getInstance().getDeclarationOfInterestsRepository();
        // Limpeza de segurança para garantir isolamento entre testes
        repository.findAll().removeIf(d -> d.getSubmittedBy().getEmail().startsWith("test"));

        service = new IncomeEvolutionService(repository);

        agent = new PoliticalAgent("Joao Teste", "test.joao@teste.com", "JOA123abc", "123456789");
        Institution parlamento = new Institution("Assembleia da República", InstitutionType.PARLIAMENT);
        mandate = new Mandate(LocalDate.of(2020, 1, 1), PoliticalRole.DEPUTY, parlamento, "Mandato Teste");
        validator = new EthicsCommitteeMember("Ana Etica", "ana@isep.pt", "ANA123abc");
    }

    /**
     * Caminho 1: Erro de Cronologia (Data Início > Data Fim)
     */
    @Test
    void ensureExceptionIsThrownForInvalidChronology() {
        assertThrows(IllegalArgumentException.class, () -> {
            service.generateEvolutionReport(agent, LocalDate.of(2025, 1, 1), LocalDate.of(2020, 1, 1));
        });
    }

    /**
     * Caminho 2: Zero Dados (Nenhuma declaração validada no período)
     */
    @Test
    void ensureReportHandlesNoValidatedDeclarations() {
        List<String> report = service.generateEvolutionReport(agent, LocalDate.of(2020, 1, 1), LocalDate.of(2020, 12, 31));

        assertTrue(report.stream().anyMatch(s -> s.contains("There are no VALIDATED declarations")),
                "Deveria informar que não existem declarações validadas.");
    }

    /**
     * Caminho 3: Apenas 1 Declaração (Aviso de impossibilidade de cálculo)
     */
    @Test
    void ensureReportHandlesSingleDeclaration() {
        repository.save(createValidatedDeclaration(2020, "2020-05-10", 1000.0));

        List<String> report = service.generateEvolutionReport(agent, LocalDate.of(2020, 1, 1), LocalDate.of(2020, 12, 31));

        assertTrue(report.stream().anyMatch(s -> s.contains("only 1 validated declaration")),
                "Deveria avisar que com apenas 1 declaração não há evolução.");
    }

    /**
     * Caminho 4: Duas ou mais Declarações (Cálculo de variação matemática)
     */
    @Test
    void ensureCalculationIsCorrectForMultipleDeclarations() {
        repository.save(createValidatedDeclaration(2020, "2020-01-01", 1000.0));
        repository.save(createValidatedDeclaration(2021, "2021-01-01", 1500.0));

        List<String> report = service.generateEvolutionReport(agent, LocalDate.of(2020, 1, 1), LocalDate.of(2021, 12, 31));

        assertTrue(report.stream().anyMatch(s -> s.contains("500") && s.contains("Variation")), "Variação absoluta errada.");
        assertTrue(report.stream().anyMatch(s -> s.contains("50") && s.contains("%")), "Variação relativa errada.");
    }

    /**
     * Caminho 5: Agrupamento por Fonte (Breakdown)
     */
    @Test
    void ensureBreakdownGroupsBySourceCorrectly() {
        DeclarationOfInterests decl = new DeclarationOfInterests();
        decl.setReferenceYear(2020);
        decl.setSubmissionDate("2020-05-10");
        decl.getIncomeSection().addItem(new IncomeItem(new Money(500, "EUR"), "R1", IncomeSource.RENTAL, null, LocalDate.of(2020,1,1), null));
        decl.getIncomeSection().addItem(new IncomeItem(new Money(300, "EUR"), "R2", IncomeSource.RENTAL, null, LocalDate.of(2020,1,1), null));
        decl.submit(agent, mandate);
        decl.validateBy(validator);
        repository.save(decl);

        List<String> report = service.generateEvolutionReport(agent, LocalDate.of(2020, 1, 1), LocalDate.of(2020, 12, 31));

        assertTrue(report.stream().anyMatch(s -> s.contains("RENTAL") && s.contains("800")), "Soma do breakdown falhou.");
    }

    /**
     * Caminho 6: Divisão por Zero (Caso a declaração anterior tenha total 0)
     */
    @Test
    void ensureRelativeVariationHandlesPreviousZeroValue() {
        repository.save(createValidatedDeclaration(2020, "2020-01-01", 0.0));
        repository.save(createValidatedDeclaration(2021, "2021-01-01", 1000.0));

        List<String> report = service.generateEvolutionReport(agent, LocalDate.of(2020, 1, 1), LocalDate.of(2021, 12, 31));

        assertTrue(report.stream().anyMatch(s -> s.contains("N/A")), "Deveria apresentar N/A para divisão por zero.");
    }

    /**
     * Caminho 7: Filtro por Agente (Garantir que não vê declarações de outros políticos)
     */
    @Test
    void ensureServiceIgnoresDeclarationsFromOtherAgents() {
        PoliticalAgent otherAgent = new PoliticalAgent("Outro", "test.outro@teste.com", "OUT123abc", "000000000");
        DeclarationOfInterests otherDecl = new DeclarationOfInterests();
        otherDecl.setReferenceYear(2020);
        otherDecl.setSubmissionDate("2020-01-01");
        otherDecl.submit(otherAgent, mandate);
        otherDecl.validateBy(validator);
        repository.save(otherDecl);

        List<String> report = service.generateEvolutionReport(agent, LocalDate.of(2020, 1, 1), LocalDate.of(2021, 12, 31));

        assertTrue(report.stream().anyMatch(s -> s.contains("There are no VALIDATED declarations")),
                "O serviço deveria ignorar dados de outros agentes.");
    }

    // Helper method
    private DeclarationOfInterests createValidatedDeclaration(int year, String date, double amount) {
        DeclarationOfInterests decl = new DeclarationOfInterests();
        decl.setReferenceYear(year);
        decl.setSubmissionDate(date);
        if (amount >= 0) {
            decl.getIncomeSection().addItem(new IncomeItem(new Money(amount, "EUR"), "Salary", IncomeSource.OTHER, null, LocalDate.of(year,1,1), null));
        }
        decl.submit(agent, mandate);
        decl.validateBy(validator);
        return decl;
    }
}