package pt.ipp.isep.dei.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import pt.ipp.isep.dei.domain.institution.Function;
import pt.ipp.isep.dei.repository.FunctionRepository;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for {@link RegisterFunctionService} — US05 acceptance criteria.
 */
class RegisterFunctionServiceTest {

    private FunctionRepository repo;
    private RegisterFunctionService service;

    @BeforeEach
    void setUp() {
        repo = new FunctionRepository();
        service = new RegisterFunctionService(repo);
    }

    @Test
    void constructor_nullRepository_throws() {
        assertThrows(IllegalArgumentException.class, () -> new RegisterFunctionService(null));
    }

    @Test
    void register_AC1_isInstitutionAgnostic_persistsSingleFunction() {
        // AC1: functions are generic across institutions — no institution is
        // referenced at registration time; the registration produces a single
        // reusable Function entry.
        Function f = service.register("Deputado");
        assertNotNull(f);
        assertEquals("Deputado", f.getName());
        assertEquals(1, repo.findAll().size());
        assertSame(f, repo.findAll().get(0));
    }

    @Test
    void register_AC2_availableForLaterSelection() {
        // AC2: after registration, the function is selectable. We assert that
        // it surfaces through the read-side helper used by US06.
        service.register("Deputado");
        assertNotNull(repo.findByName("Deputado"));
    }

    @Test
    void register_nullName_throws() {
        assertThrows(IllegalArgumentException.class, () -> service.register(null));
    }

    @Test
    void register_blankName_throws() {
        assertThrows(IllegalArgumentException.class, () -> service.register("   "));
    }

    @Test
    void register_duplicateName_throwsIllegalState() {
        service.register("Deputado");
        assertThrows(IllegalStateException.class, () -> service.register("Deputado"));
    }

    @Test
    void register_duplicateName_caseInsensitive_throws() {
        service.register("Deputado");
        assertThrows(IllegalStateException.class, () -> service.register("DEPUTADO"));
    }

    @Test
    void register_trimsName() {
        Function f = service.register("  Deputado  ");
        assertEquals("Deputado", f.getName());
    }
}
