package pt.ipp.isep.dei.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import pt.ipp.isep.dei.domain.enums.InstitutionType;
import pt.ipp.isep.dei.domain.institution.Institution;
import pt.ipp.isep.dei.repository.InstitutionRepository;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Integration test between the US03 controller and its service.
 */
class ListInstitutionsControllerTest {

    private InstitutionRepository repo;
    private ListInstitutionsController controller;

    @BeforeEach
    void setUp() {
        repo = new InstitutionRepository();
        controller = new ListInstitutionsController(repo);
    }

    @Test
    void list_emptyRepo_returnsEmptyMap() {
        assertTrue(controller.listGroupedByTypeSorted().isEmpty());
    }

    @Test
    void list_returnsGroupedSortedView() {
        repo.save(new Institution("Zeta", InstitutionType.COMPANY));
        repo.save(new Institution("Alpha", InstitutionType.COMPANY));

        Map<InstitutionType, List<Institution>> grouped = controller.listGroupedByTypeSorted();
        List<Institution> companies = grouped.get(InstitutionType.COMPANY);
        assertEquals("Alpha", companies.get(0).getName());
        assertEquals("Zeta", companies.get(1).getName());
    }

    @Test
    void constructor_nullService_throws() {
        assertThrows(IllegalArgumentException.class,
                () -> new ListInstitutionsController((pt.ipp.isep.dei.service.ListInstitutionsService) null));
    }
}
