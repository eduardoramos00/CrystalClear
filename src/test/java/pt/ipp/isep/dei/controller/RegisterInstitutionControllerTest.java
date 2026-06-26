package pt.ipp.isep.dei.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import pt.ipp.isep.dei.domain.enums.InstitutionType;
import pt.ipp.isep.dei.domain.institution.Institution;
import pt.ipp.isep.dei.domain.institution.Municipality;
import pt.ipp.isep.dei.repository.InstitutionRepository;
import pt.ipp.isep.dei.repository.MunicipalityRepository;
import pt.ipp.isep.dei.repository.ParishRepository;
import pt.ipp.isep.dei.service.LocationService;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Thin integration test between the US04 controller and its service,
 * exercising the type catalogue exposed to the UI and the register pathway.
 */
class RegisterInstitutionControllerTest {

    private InstitutionRepository repo;
    private RegisterInstitutionController controller;

    @BeforeEach
    void setUp() {
        repo = new InstitutionRepository();
        LocationService locationService = new LocationService(new MunicipalityRepository(), new ParishRepository());
        controller = new RegisterInstitutionController(repo, locationService);
    }

    @Test
    void getInstitutionTypes_returnsAllEnumValues() {
        List<InstitutionType> types = controller.getInstitutionTypes();
        assertEquals(InstitutionType.values().length, types.size());
        for (InstitutionType t : InstitutionType.values()) {
            assertTrue(types.contains(t));
        }
    }

    @Test
    void register_persistsInRepository() {
        Institution i = controller.register(
                "Acme", InstitutionType.COMPANY,
                "500111222", "nature", "address",
                new Municipality("Porto"), null);
        assertEquals(1, repo.findAll().size());
        assertEquals("Acme", i.getName());
    }

    @Test
    void register_nullType_propagates() {
        assertThrows(IllegalArgumentException.class, () -> controller.register(
                "Acme", null, "500111222", "nature", "address",
                new Municipality("Porto"), null));
    }

    @Test
    void register_duplicateNif_propagates() {
        controller.register("Acme", InstitutionType.COMPANY, "500111222",
                "nature", "address", new Municipality("Porto"), null);
        assertThrows(IllegalStateException.class, () -> controller.register(
                "Other", InstitutionType.FOUNDATION, "500111222",
                "nature", "address", new Municipality("Porto"), null));
    }

    @Test
    void constructor_nullService_throws() {
        LocationService locationService = new LocationService(new MunicipalityRepository(), new ParishRepository());
        assertThrows(IllegalArgumentException.class,
                () -> new RegisterInstitutionController((pt.ipp.isep.dei.service.RegisterInstitutionService) null, locationService));
    }
}
