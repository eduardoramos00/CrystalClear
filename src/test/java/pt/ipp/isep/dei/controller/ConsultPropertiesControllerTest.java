package pt.ipp.isep.dei.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import pt.ipp.isep.dei.domain.declaration.DeclarationOfInterests;
import pt.ipp.isep.dei.domain.declaration.item.RealEstate;
import pt.ipp.isep.dei.domain.declaration.item.Vehicle;
import pt.ipp.isep.dei.domain.enums.AssetType;
import pt.ipp.isep.dei.domain.enums.InstitutionType;
import pt.ipp.isep.dei.domain.enums.PoliticalRole;
import pt.ipp.isep.dei.domain.enums.VehicleType;
import pt.ipp.isep.dei.domain.institution.Institution;
import pt.ipp.isep.dei.domain.institution.Municipality;
import pt.ipp.isep.dei.domain.institution.Parish;
import pt.ipp.isep.dei.domain.mandate.Mandate;
import pt.ipp.isep.dei.domain.user.EthicsCommitteeMember;
import pt.ipp.isep.dei.domain.user.PoliticalAgent;
import pt.ipp.isep.dei.domain.utils.Money;
import pt.ipp.isep.dei.repository.DeclarationOfInterestsRepository;
import pt.ipp.isep.dei.repository.PoliticalAgentRepository;
import pt.ipp.isep.dei.repository.Repositories;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ConsultPropertiesControllerTest {

    private ConsultPropertiesController controller;
    private DeclarationOfInterestsRepository declRepo;
    private PoliticalAgent agent;
    private Mandate mandate;
    private EthicsCommitteeMember validator;

    @BeforeEach
    void setUp() {
        // Arrange - Setup do ambiente e repositórios
        declRepo = Repositories.getInstance().getDeclarationOfInterestsRepository();
        PoliticalAgentRepository agentRepo = Repositories.getInstance().getPoliticalAgentRepository();

        // Limpeza de segurança (usando email de teste para isolamento)
        declRepo.findAll().removeIf(d -> d.getSubmittedBy().getEmail().startsWith("test"));

        controller = new ConsultPropertiesController(declRepo, agentRepo);

        agent = new PoliticalAgent("Politico Teste", "test.politico@gov.pt", "PASS123abc", "123456789");
        Institution governo = new Institution("Governo", InstitutionType.GOVERNMENT);
        mandate = new Mandate(LocalDate.of(2020, 1, 1), PoliticalRole.MAYOR, governo, "Mandato");
        validator = new EthicsCommitteeMember("Membro Etica", "etica@isep.ipp.pt", "ETI123abc");
    }

    /**
     * Caminho 1: Filtro por Agente (Garantir que não vê imóveis de outros políticos)
     */
    @Test
    void ensureControllerIgnoresPropertiesFromOtherAgents() {
        // Arrange
        PoliticalAgent otherAgent = new PoliticalAgent("Outro", "test.outro@gov.pt", "OUT123abc", "000000000");
        repositorySaveRealEstate(otherAgent, "2021-01-01", "Casa do Outro");

        // Act
        List<String> results = controller.getAgentPropertiesOnDate(agent, LocalDate.now());

        // Assert
        assertTrue(results.isEmpty(), "Não deveria listar propriedades de outros agentes.");
    }

    /**
     * Caminho 2: Filtro por Data (Ignorar declarações submetidas após a data de consulta)
     */
    @Test
    void ensureFutureDeclarationsAreIgnored() {
        // Arrange
        repositorySaveRealEstate(agent, "2021-05-20", "Vivenda");
        LocalDate specificDate = LocalDate.of(2021, 01, 01);

        // Act
        List<String> results = controller.getAgentPropertiesOnDate(agent, specificDate);

        // Assert
        assertTrue(results.isEmpty(), "Não deveria listar propriedades submetidas após a data limite especificada.");
    }

    /**
     * Caminho 3: Filtro por Estado (Apenas declarações VALIDATED)
     */
    @Test
    void ensureOnlyValidatedDeclarationsAreProcessed() {
        // Arrange
        // Criar uma declaração, mas NÃO validar (fica como DRAFT/SUBMITTED)
        DeclarationOfInterests draftDecl = new DeclarationOfInterests();
        draftDecl.setSubmissionDate("2021-01-01");
        draftDecl.getAssetSection().addItem(createRealEstate("Casa Draft"));
        draftDecl.submit(agent, mandate);
        declRepo.save(draftDecl);

        // Act
        List<String> results = controller.getAgentPropertiesOnDate(agent, LocalDate.now());

        // Assert
        assertTrue(results.isEmpty(), "Apenas declarações VALIDATED devem ser consultadas.");
    }

    /**
     * Caminho 4: Filtro por Tipo de Ativo (Ignorar Veículos, mostrar apenas RealEstate)
     */
    @Test
    void ensureOnlyRealEstateIsListedInPropertiesConsultation() {
        // Arrange
        DeclarationOfInterests decl = new DeclarationOfInterests();
        decl.setSubmissionDate("2021-01-01");
        decl.getAssetSection().addItem(createRealEstate("Apartamento"));
        // Adicionar um veículo (não deve aparecer no relatório de US11)
        decl.getAssetSection().addItem(new Vehicle("Carro Luxo", VehicleType.CAR, "AA-00-BB", new Money(50000, "EUR"), LocalDate.now()));
        decl.submit(agent, mandate);
        decl.validateBy(validator);
        declRepo.save(decl);

        // Act
        List<String> results = controller.getAgentPropertiesOnDate(agent, LocalDate.now());

        // Assert
        assertEquals(1, results.size(), "Deveria listar apenas o Apartamento e ignorar o Veículo.");
        assertTrue(results.get(0).contains("Apartamento"));
    }

    /**
     * Caminho 5: Regra de Privacidade - Cidadão (Ocultação da Morada)
     */
    @Test
    void ensurePrivacyRuleHidesAddressForCitizens() {
        // Arrange
        // Como no teste não há login ativo, o controller assume por defeito o papel de Cidadão
        repositorySaveRealEstate(agent, "2021-01-01", "Vivenda Secreta");

        // Act
        List<String> results = controller.getAgentPropertiesOnDate(agent, LocalDate.now());

        // Assert
        String report = results.get(0);
        assertFalse(report.contains("Rua do Teste n1"), "A morada exata deve estar oculta para cidadãos.");
        assertTrue(report.contains("Porto"), "A localidade deve estar visível.");
    }

    /**
     * Caminho 6: Múltiplas Declarações (Acumular propriedades de várias declarações válidas)
     */
    @Test
    void ensurePropertiesFromMultipleDeclarationsAreAggregated() {
        // Arrange
        repositorySaveRealEstate(agent, "2020-01-01", "Casa 1");
        repositorySaveRealEstate(agent, "2021-01-01", "Casa 2");

        // Act
        List<String> results = controller.getAgentPropertiesOnDate(agent, LocalDate.now());

        // Assert
        assertEquals(2, results.size(), "Deveria listar as propriedades de todas as declarações validadas no período.");
    }

    // --- Métodos Auxiliares para limpeza dos testes ---

    private RealEstate createRealEstate(String desc) {
        return new RealEstate(desc, AssetType.URBAN, "Rua do Teste n1",
                new Municipality("Porto"), new Parish("Cedofeita", new Municipality("Porto")),
                new Money(100000, "EUR"), LocalDate.of(2010, 1, 1));
    }

    private void repositorySaveRealEstate(PoliticalAgent owner, String subDate, String desc) {
        DeclarationOfInterests decl = new DeclarationOfInterests();
        decl.setSubmissionDate(subDate);
        decl.getAssetSection().addItem(createRealEstate(desc));
        decl.submit(owner, mandate);
        decl.validateBy(validator);
        declRepo.save(decl);
    }
}