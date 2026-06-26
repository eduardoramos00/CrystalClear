package pt.ipp.isep.dei.repository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import pt.ipp.isep.dei.domain.declaration.DeclarationOfInterests;
import pt.ipp.isep.dei.domain.enums.DeclarationStatus;
import pt.ipp.isep.dei.domain.user.PoliticalAgent;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class DeclarationOfInterestsRepositoryTest {

    private DeclarationOfInterestsRepository repository;
    private PoliticalAgent agent;

    @BeforeEach
    void setUp() {
        repository = new DeclarationOfInterestsRepository();
        agent = new PoliticalAgent("Agente", "a@test.com", "AGE123abc", "1");
    }

    @Test
    void ensureFindByStatusWorks() {
        DeclarationOfInterests decl = new DeclarationOfInterests(); // Estado DRAFT por defeito
        repository.save(decl);

        List<DeclarationOfInterests> drafts = repository.findByStatus(DeclarationStatus.DRAFT);
        List<DeclarationOfInterests> validated = repository.findByStatus(DeclarationStatus.VALIDATED);

        assertEquals(1, drafts.size());
        assertTrue(validated.isEmpty());
    }

    @Test
    void ensureFindByIndexThrowsExceptionForInvalidIndex() {
        assertThrows(IllegalArgumentException.class, () -> repository.findByIndex(0));
    }
}