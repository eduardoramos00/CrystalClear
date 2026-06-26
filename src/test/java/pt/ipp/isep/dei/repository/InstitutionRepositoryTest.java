package pt.ipp.isep.dei.repository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import pt.ipp.isep.dei.domain.enums.InstitutionType;
import pt.ipp.isep.dei.domain.institution.Institution;

import java.util.Iterator;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for {@link InstitutionRepository}, covering the lookup and
 * grouping helpers added for US03/US04.
 */
class InstitutionRepositoryTest {

    private InstitutionRepository repo;

    @BeforeEach
    void setUp() {
        repo = new InstitutionRepository();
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
    void findByType_null_throws() {
        assertThrows(IllegalArgumentException.class, () -> repo.findByType(null));
    }

    @Test
    void findByType_returnsOnlyMatching() {
        repo.save(new Institution("A", InstitutionType.COMPANY));
        repo.save(new Institution("B", InstitutionType.POLITICAL_PARTY));
        List<Institution> companies = repo.findByType(InstitutionType.COMPANY);
        assertEquals(1, companies.size());
        assertEquals("A", companies.get(0).getName());
    }

    @Test
    void findByTaxRegistrationNumber_null_returnsNull() {
        assertNull(repo.findByTaxRegistrationNumber(null));
    }

    @Test
    void findByTaxRegistrationNumber_blank_returnsNull() {
        assertNull(repo.findByTaxRegistrationNumber("   "));
    }

    @Test
    void findByTaxRegistrationNumber_caseInsensitiveAndTrimmed() {
        repo.save(new Institution("A", InstitutionType.COMPANY, "abc123"));
        assertNotNull(repo.findByTaxRegistrationNumber("  ABC123 "));
    }

    @Test
    void existsByTaxRegistrationNumber_true_whenPresent() {
        repo.save(new Institution("A", InstitutionType.COMPANY, "500111222"));
        assertTrue(repo.existsByTaxRegistrationNumber("500111222"));
    }

    @Test
    void existsByTaxRegistrationNumber_false_whenAbsent() {
        repo.save(new Institution("A", InstitutionType.COMPANY, "500111222"));
        assertFalse(repo.existsByTaxRegistrationNumber("999"));
    }

    @Test
    void existsByTaxRegistrationNumber_false_whenBlank() {
        assertFalse(repo.existsByTaxRegistrationNumber("   "));
    }

    @Test
    void findAllGroupedByTypeSorted_emptyRepo_returnsEmptyMap() {
        assertTrue(repo.findAllGroupedByTypeSorted().isEmpty());
    }

    @Test
    void findAllGroupedByTypeSorted_omitsEmptyGroups() {
        repo.save(new Institution("Foo", InstitutionType.COMPANY));
        Map<InstitutionType, List<Institution>> grouped = repo.findAllGroupedByTypeSorted();
        assertEquals(1, grouped.size());
        assertTrue(grouped.containsKey(InstitutionType.COMPANY));
    }

    @Test
    void findAllGroupedByTypeSorted_sortsAlphabeticallyWithinGroup() {
        // AC1: alphabetical within each group; case-insensitive.
        repo.save(new Institution("zeta", InstitutionType.COMPANY));
        repo.save(new Institution("Alpha", InstitutionType.COMPANY));
        repo.save(new Institution("Mango", InstitutionType.COMPANY));

        List<Institution> companies = repo.findAllGroupedByTypeSorted().get(InstitutionType.COMPANY);
        assertEquals("Alpha", companies.get(0).getName());
        assertEquals("Mango", companies.get(1).getName());
        assertEquals("zeta", companies.get(2).getName());
    }

    @Test
    void findAllGroupedByTypeSorted_preservesEnumOrderingOfKeys() {
        repo.save(new Institution("Foo Foundation", InstitutionType.FOUNDATION));
        repo.save(new Institution("Foo Company", InstitutionType.COMPANY));
        repo.save(new Institution("Foo Party", InstitutionType.POLITICAL_PARTY));

        Iterator<InstitutionType> keys = repo.findAllGroupedByTypeSorted().keySet().iterator();
        assertEquals(InstitutionType.COMPANY, keys.next());
        assertEquals(InstitutionType.POLITICAL_PARTY, keys.next());
        assertEquals(InstitutionType.FOUNDATION, keys.next());
    }
}
