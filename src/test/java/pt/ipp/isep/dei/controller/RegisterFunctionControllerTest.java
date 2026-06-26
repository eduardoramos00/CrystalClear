package pt.ipp.isep.dei.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import pt.ipp.isep.dei.domain.institution.Function;
import pt.ipp.isep.dei.repository.FunctionRepository;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Integration test between the US05 controller and its service.
 */
class RegisterFunctionControllerTest {

    private FunctionRepository repo;
    private RegisterFunctionController controller;

    @BeforeEach
    void setUp() {
        repo = new FunctionRepository();
        controller = new RegisterFunctionController(repo);
    }

    @Test
    void register_persistsInRepository() {
        Function f = controller.register("Deputado");
        assertEquals(1, repo.findAll().size());
        assertEquals("Deputado", f.getName());
    }

    @Test
    void register_duplicateName_propagatesIllegalState() {
        controller.register("Deputado");
        assertThrows(IllegalStateException.class, () -> controller.register("Deputado"));
    }

    @Test
    void register_blank_propagatesIllegalArgument() {
        assertThrows(IllegalArgumentException.class, () -> controller.register("   "));
    }

    @Test
    void constructor_nullService_throws() {
        assertThrows(IllegalArgumentException.class,
                () -> new RegisterFunctionController((pt.ipp.isep.dei.service.RegisterFunctionService) null));
    }
}
