package pt.ipp.isep.dei.repository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import pt.ipp.isep.dei.domain.institution.Function;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for {@link FunctionRepository}, focused on the lookup helpers
 * introduced for US05.
 */
class FunctionRepositoryTest {

    private FunctionRepository repo;

    @BeforeEach
    void setUp() {
        repo = new FunctionRepository();
    }

    @Test
    void save_null_throws() {
        assertThrows(IllegalArgumentException.class, () -> repo.save(null));
    }

    @Test
    void findAll_emptyByDefault() {
        assertTrue(repo.findAll().isEmpty());
    }

    @Test
    void findByName_null_returnsNull() {
        assertNull(repo.findByName(null));
    }

    @Test
    void findByName_blank_returnsNull() {
        assertNull(repo.findByName("   "));
    }

    @Test
    void findByName_caseInsensitiveAndTrimmed() {
        repo.save(new Function("Deputado"));
        assertNotNull(repo.findByName("  deputado "));
    }

    @Test
    void findByName_returnsNullWhenAbsent() {
        repo.save(new Function("Deputado"));
        assertNull(repo.findByName("Ministro"));
    }

    @Test
    void existsByName_true_whenPresent() {
        repo.save(new Function("Deputado"));
        assertTrue(repo.existsByName("Deputado"));
    }

    @Test
    void existsByName_false_whenAbsent() {
        assertFalse(repo.existsByName("Deputado"));
    }
}
