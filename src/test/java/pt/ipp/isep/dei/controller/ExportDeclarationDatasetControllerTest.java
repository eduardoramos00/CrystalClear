package pt.ipp.isep.dei.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import pt.ipp.isep.dei.domain.declaration.DeclarationOfInterests;
import pt.ipp.isep.dei.domain.enums.DeclarationType;
import pt.ipp.isep.dei.domain.enums.InstitutionType;
import pt.ipp.isep.dei.domain.enums.PoliticalRole;
import pt.ipp.isep.dei.domain.institution.Institution;
import pt.ipp.isep.dei.domain.mandate.Mandate;
import pt.ipp.isep.dei.domain.user.EthicsCommitteeMember;
import pt.ipp.isep.dei.domain.user.PoliticalAgent;
import pt.ipp.isep.dei.repository.DeclarationOfInterestsRepository;
import pt.ipp.isep.dei.service.ExportDeclarationDatasetService;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Integration tests for {@link ExportDeclarationDatasetController} — US24.
 */
public class ExportDeclarationDatasetControllerTest {

    private DeclarationOfInterestsRepository declarationRepo;
    private ExportDeclarationDatasetController controller;
    private PoliticalAgent agent;
    private Mandate mandate;
    private EthicsCommitteeMember validator;

    @BeforeEach
    void setUp() {
        declarationRepo = new DeclarationOfInterestsRepository();
        controller = new ExportDeclarationDatasetController(
                declarationRepo, new ExportDeclarationDatasetService());
        agent = new PoliticalAgent("Joao Silva", "joao@gov.pt", "SECret123", "123456789");
        Institution parlamento = new Institution("Assembleia da República", InstitutionType.PARLIAMENT);
        mandate = new Mandate(LocalDate.of(2024, 1, 1), PoliticalRole.DEPUTY, parlamento, "XV");
        agent.addMandate(mandate);
        validator = new EthicsCommitteeMember("Ana", "a@e.pt", "ANA123eti");
    }

    private DeclarationOfInterests savedValidated(DeclarationType type, String date) {
        DeclarationOfInterests d = new DeclarationOfInterests();
        d.setDeclarationType(type);
        d.setReferenceYear(2024);
        d.setSubmissionDate(date);
        d.submit(agent, mandate);
        d.validateBy(validator);
        declarationRepo.save(d);
        return d;
    }

    // Test 1 — happy path: writes the CSV with the expected header + rows.
    @Test
    void export_writesFileWithHeaderAndRows(@TempDir Path tmp) throws IOException {
        savedValidated(DeclarationType.INITIAL, "2024-03-15");
        Path out = tmp.resolve("declarations.csv");
        int rows = controller.export(out);

        assertEquals(1, rows);
        assertTrue(Files.exists(out));
        List<String> lines = Files.readAllLines(out, StandardCharsets.UTF_8);
        assertEquals(2, lines.size());
        assertEquals(ExportDeclarationDatasetService.HEADER, lines.get(0));
    }

    // Test 2 — no validated declarations produces a header-only file.
    @Test
    void export_noValidatedDeclarations_writesHeaderOnly(@TempDir Path tmp) throws IOException {
        Path out = tmp.resolve("declarations-empty.csv");
        int rows = controller.export(out);
        assertEquals(0, rows);
        assertEquals(ExportDeclarationDatasetService.HEADER + "\n",
                Files.readString(out, StandardCharsets.UTF_8));
    }

    // Test 3 — controller rejects null collaborators.
    @Test
    void controllerRejectsNullCollaborators() {
        assertThrows(IllegalArgumentException.class,
                () -> new ExportDeclarationDatasetController(null,
                        new ExportDeclarationDatasetService()));
        assertThrows(IllegalArgumentException.class,
                () -> new ExportDeclarationDatasetController(declarationRepo, null));
    }
}
