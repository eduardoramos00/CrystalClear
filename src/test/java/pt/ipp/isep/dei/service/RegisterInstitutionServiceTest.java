package pt.ipp.isep.dei.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import pt.ipp.isep.dei.domain.enums.InstitutionType;
import pt.ipp.isep.dei.domain.institution.Institution;
import pt.ipp.isep.dei.domain.institution.Municipality;
import pt.ipp.isep.dei.domain.institution.Parish;
import pt.ipp.isep.dei.repository.InstitutionRepository;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for {@link RegisterInstitutionService} — US04 acceptance criteria.
 */
class RegisterInstitutionServiceTest {

    private InstitutionRepository repo;
    private RegisterInstitutionService service;
    private Municipality porto;
    private Parish paranhos;

    @BeforeEach
    void setUp() {
        repo = new InstitutionRepository();
        service = new RegisterInstitutionService(repo);
        porto = new Municipality("Porto");
        paranhos = new Parish("Paranhos", new Municipality("Porto"));
    }

    @Test
    void constructor_nullRepository_throws() {
        assertThrows(IllegalArgumentException.class, () -> new RegisterInstitutionService(null));
    }

    // AC1 — Type from predefined enum
    @Test
    void register_AC1_allTypes_succeed() {
        int idx = 0;
        for (InstitutionType t : InstitutionType.values()) {
            Institution i = service.register("Org " + idx, t, "NIF" + idx,
                    "nature", "address", porto, null);
            assertEquals(t, i.getInstitutionType());
            idx++;
        }
        assertEquals(InstitutionType.values().length, repo.findAll().size());
    }

    @Test
    void register_AC1_nullType_throws() {
        assertThrows(IllegalArgumentException.class, () -> service.register(
                "Acme", null, "500111222", "nature", "address", porto, null));
    }

    // AC2 — Required identifying fields
    @Test
    void register_AC2_nullName_throws() {
        assertThrows(IllegalArgumentException.class, () -> service.register(
                null, InstitutionType.COMPANY, "500111222", "nature", "address", porto, null));
    }

    @Test
    void register_AC2_blankName_throws() {
        assertThrows(IllegalArgumentException.class, () -> service.register(
                "   ", InstitutionType.COMPANY, "500111222", "nature", "address", porto, null));
    }

    @Test
    void register_AC2_nullNif_throws() {
        assertThrows(IllegalArgumentException.class, () -> service.register(
                "Acme", InstitutionType.COMPANY, null, "nature", "address", porto, null));
    }

    @Test
    void register_AC2_blankNif_throws() {
        assertThrows(IllegalArgumentException.class, () -> service.register(
                "Acme", InstitutionType.COMPANY, "   ", "nature", "address", porto, null));
    }

    @Test
    void register_AC2_nullNature_throws() {
        assertThrows(IllegalArgumentException.class, () -> service.register(
                "Acme", InstitutionType.COMPANY, "500111222", null, "address", porto, null));
    }

    @Test
    void register_AC2_nullAddress_throws() {
        assertThrows(IllegalArgumentException.class, () -> service.register(
                "Acme", InstitutionType.COMPANY, "500111222", "nature", null, porto, null));
    }

    @Test
    void register_municipalityRequired_throws() {
        assertThrows(IllegalArgumentException.class, () -> service.register(
                "Acme", InstitutionType.COMPANY, "500111222", "nature", "address", null, null));
    }

    @Test
    void register_happyPath_persistsAndReturnsInstitution() {
        Institution result = service.register("Acme", InstitutionType.COMPANY,
                "500111222", "Tech consulting", "Rua A, 1", porto, paranhos);

        assertNotNull(result);
        assertEquals("Acme", result.getName());
        assertEquals("500111222", result.getTaxRegistrationNumber());
        assertEquals("Tech consulting", result.getNature());
        assertEquals("Rua A, 1", result.getAddress());
        assertSame(porto, result.getMunicipality());
        assertSame(paranhos, result.getParish());
        assertEquals(1, repo.findAll().size());
    }

    @Test
    void register_parishOptional_omittedSucceeds() {
        Institution result = service.register("Acme", InstitutionType.COMPANY,
                "500111222", "nature", "address", porto, null);
        assertNull(result.getParish());
    }

    @Test
    void register_duplicateNif_throwsIllegalState() {
        service.register("Acme", InstitutionType.COMPANY,
                "500111222", "nature", "address", porto, null);
        assertThrows(IllegalStateException.class, () -> service.register(
                "Other", InstitutionType.FOUNDATION,
                "500111222", "nature", "address", porto, null));
    }

    @Test
    void register_duplicateNif_caseInsensitive_throws() {
        service.register("Acme", InstitutionType.COMPANY,
                "abc123", "nature", "address", porto, null);
        assertThrows(IllegalStateException.class, () -> service.register(
                "Other", InstitutionType.FOUNDATION,
                "ABC123", "nature", "address", porto, null));
    }

    @Test
    void register_trimsLeadingTrailingNameWhitespace() {
        Institution i = service.register("  Acme  ", InstitutionType.COMPANY,
                "500111222", "nature", "address", porto, null);
        assertEquals("Acme", i.getName());
    }
}
