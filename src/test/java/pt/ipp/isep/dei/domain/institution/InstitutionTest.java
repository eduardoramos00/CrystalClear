package pt.ipp.isep.dei.domain.institution;

import org.junit.jupiter.api.Test;
import pt.ipp.isep.dei.domain.enums.InstitutionType;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for the {@link Institution} domain entity, covering both the
 * pre-existing constructors and the new US04 attributes (nature, address,
 * municipality, parish).
 */
class InstitutionTest {

    @Test
    void twoArg_keepsBackwardCompatibility() {
        Institution i = new Institution("Acme", InstitutionType.COMPANY);
        assertEquals("Acme", i.getName());
        assertEquals(InstitutionType.COMPANY, i.getInstitutionType());
        assertNull(i.getTaxRegistrationNumber());
        assertNull(i.getNature());
        assertNull(i.getAddress());
        assertNull(i.getMunicipality());
        assertNull(i.getParish());
    }

    @Test
    void threeArg_storesTrimmedNif() {
        Institution i = new Institution("Acme", InstitutionType.COMPANY, "  500111222  ");
        assertEquals("500111222", i.getTaxRegistrationNumber());
    }

    @Test
    void threeArg_blankNif_storesNull() {
        Institution i = new Institution("Acme", InstitutionType.COMPANY, "   ");
        assertNull(i.getTaxRegistrationNumber());
    }

    @Test
    void fullConstructor_storesAllFields() {
        Municipality m = new Municipality("Porto");
        Parish p = new Parish("Paranhos", new Municipality("Porto"));
        Institution i = new Institution("Acme", InstitutionType.COMPANY,
                "500111222", "Tech consulting", "Rua A, 1", m, p);

        assertEquals("Acme", i.getName());
        assertEquals(InstitutionType.COMPANY, i.getInstitutionType());
        assertEquals("500111222", i.getTaxRegistrationNumber());
        assertEquals("Tech consulting", i.getNature());
        assertEquals("Rua A, 1", i.getAddress());
        assertSame(m, i.getMunicipality());
        assertSame(p, i.getParish());
    }

    @Test
    void fullConstructor_allowsNullParish() {
        Municipality m = new Municipality("Porto");
        Institution i = new Institution("Acme", InstitutionType.COMPANY,
                "500111222", "Nature", "Address", m, null);
        assertNull(i.getParish());
    }

    @Test
    void setName_null_throws() {
        Institution i = new Institution("Acme", InstitutionType.COMPANY);
        assertThrows(IllegalArgumentException.class, () -> i.setName(null));
    }

    @Test
    void setName_empty_throws() {
        Institution i = new Institution("Acme", InstitutionType.COMPANY);
        assertThrows(IllegalArgumentException.class, () -> i.setName(""));
    }

    @Test
    void setInstitutionType_null_throws() {
        Institution i = new Institution("Acme", InstitutionType.COMPANY);
        assertThrows(IllegalArgumentException.class, () -> i.setInstitutionType(null));
    }

    @Test
    void setNature_blank_normalisesToNull() {
        Institution i = new Institution("Acme", InstitutionType.COMPANY);
        i.setNature("   ");
        assertNull(i.getNature());
    }

    @Test
    void setNature_trimsValue() {
        Institution i = new Institution("Acme", InstitutionType.COMPANY);
        i.setNature("  Foundation work  ");
        assertEquals("Foundation work", i.getNature());
    }

    @Test
    void setAddress_blank_normalisesToNull() {
        Institution i = new Institution("Acme", InstitutionType.COMPANY);
        i.setAddress("   ");
        assertNull(i.getAddress());
    }

    @Test
    void setAddress_trimsValue() {
        Institution i = new Institution("Acme", InstitutionType.COMPANY);
        i.setAddress("  Rua A, 1  ");
        assertEquals("Rua A, 1", i.getAddress());
    }

    @Test
    void toString_containsNameAndType() {
        Institution i = new Institution("Acme", InstitutionType.COMPANY);
        String s = i.toString();
        assertTrue(s.contains("Acme"));
        assertTrue(s.contains("COMPANY"));
    }
}
