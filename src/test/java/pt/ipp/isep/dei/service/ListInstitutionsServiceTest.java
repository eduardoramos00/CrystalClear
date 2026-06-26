package pt.ipp.isep.dei.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import pt.ipp.isep.dei.domain.enums.InstitutionType;
import pt.ipp.isep.dei.domain.institution.Institution;
import pt.ipp.isep.dei.repository.InstitutionRepository;

import java.util.Iterator;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for {@link ListInstitutionsService} — US03 acceptance criteria.
 */
class ListInstitutionsServiceTest {

    private InstitutionRepository repo;
    private ListInstitutionsService service;

    @BeforeEach
    void setUp() {
        repo = new InstitutionRepository();
        service = new ListInstitutionsService(repo);
    }

    @Test
    void constructor_nullRepository_throws() {
        assertThrows(IllegalArgumentException.class, () -> new ListInstitutionsService(null));
    }

    @Test
    void list_emptyRepo_returnsEmptyMap() {
        // Backs the "no institutions registered" alt branch of the US03 SSD.
        assertTrue(service.listGroupedByTypeSorted().isEmpty());
    }

    @Test
    void list_AC1_groupsByTypeAndSortsAlphabeticallyWithinEachGroup() {
        repo.save(new Institution("Zeta SA", InstitutionType.COMPANY));
        repo.save(new Institution("Alpha SA", InstitutionType.COMPANY));
        repo.save(new Institution("PSD", InstitutionType.POLITICAL_PARTY));
        repo.save(new Institution("Bloco", InstitutionType.POLITICAL_PARTY));

        Map<InstitutionType, List<Institution>> grouped = service.listGroupedByTypeSorted();

        assertEquals(2, grouped.size());

        List<Institution> companies = grouped.get(InstitutionType.COMPANY);
        assertEquals("Alpha SA", companies.get(0).getName());
        assertEquals("Zeta SA", companies.get(1).getName());

        List<Institution> parties = grouped.get(InstitutionType.POLITICAL_PARTY);
        assertEquals("Bloco", parties.get(0).getName());
        assertEquals("PSD", parties.get(1).getName());
    }

    @Test
    void list_AC1_omitsEmptyGroups() {
        repo.save(new Institution("Acme", InstitutionType.COMPANY));
        Map<InstitutionType, List<Institution>> grouped = service.listGroupedByTypeSorted();
        assertEquals(1, grouped.size());
        assertFalse(grouped.containsKey(InstitutionType.FOUNDATION));
    }

    @Test
    void list_AC1_caseInsensitiveSort() {
        repo.save(new Institution("banana", InstitutionType.COMPANY));
        repo.save(new Institution("Apple", InstitutionType.COMPANY));

        List<Institution> companies = service.listGroupedByTypeSorted().get(InstitutionType.COMPANY);
        assertEquals("Apple", companies.get(0).getName());
        assertEquals("banana", companies.get(1).getName());
    }

    @Test
    void list_AC1_iteratesGroupsInEnumOrder() {
        repo.save(new Institution("a", InstitutionType.ASSOCIATION));
        repo.save(new Institution("b", InstitutionType.COMPANY));
        repo.save(new Institution("c", InstitutionType.INSTITUTE));

        Iterator<InstitutionType> keys = service.listGroupedByTypeSorted().keySet().iterator();
        assertEquals(InstitutionType.COMPANY, keys.next());
        assertEquals(InstitutionType.INSTITUTE, keys.next());
        assertEquals(InstitutionType.ASSOCIATION, keys.next());
    }
}
