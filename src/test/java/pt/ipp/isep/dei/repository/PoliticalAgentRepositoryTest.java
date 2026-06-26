package pt.ipp.isep.dei.repository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import pt.ipp.isep.dei.domain.user.Administrator;
import pt.ipp.isep.dei.domain.user.PoliticalAgent;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class PoliticalAgentRepositoryTest {

    private PoliticalAgentRepository politicalRepo;
    private UserRepository userRepo;
    private PoliticalAgent agent;

    @BeforeEach
    void setUp() {
        userRepo = new UserRepository();
        politicalRepo = new PoliticalAgentRepository(userRepo);
        agent = new PoliticalAgent("Agente", "agente@test.com", "AGE123abc", "987654321");
    }

    @Test
    void ensureFindAllFiltersOnlyPoliticalAgents() {
        userRepo.save(agent);
        userRepo.save(new Administrator("Admin", "admin@test.com", "ADM123abc"));

        List<PoliticalAgent> result = politicalRepo.findAll();

        assertEquals(1, result.size());
        assertEquals(agent, result.get(0));
    }

    @Test
    void ensureFindByNationalIdWorks() {
        userRepo.save(agent);

        PoliticalAgent found = politicalRepo.findByNationalId("987654321");

        assertNotNull(found);
        assertEquals(agent, found);
    }

    @Test
    void ensureConstructorThrowsExceptionForNullRepo() {
        assertThrows(IllegalArgumentException.class, () -> new PoliticalAgentRepository(null));
    }
}