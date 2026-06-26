package pt.ipp.isep.dei.domain.institution;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class InstitutionEntitiesTest {

    @Test
    void ensureFunctionValidatesName() {
        assertThrows(IllegalArgumentException.class, () -> new Function(""));
        Function f = new Function("Diretor");
        assertEquals("Diretor", f.getName());
    }

    @Test
    void ensureParishValidatesName() {
        assertThrows(IllegalArgumentException.class, () -> new Parish(null, new Municipality("Porto")));
        Parish p = new Parish("Cedofeita", new Municipality("Porto"));
        assertEquals("Cedofeita", p.getName());
    }

    @Test
    void ensureMunicipalityManagesParishesCorrectly() {
        // Arrange
        Municipality porto = new Municipality("Porto");
        Parish p1 = new Parish("Cedofeita", new Municipality("Porto"));
        Parish p2 = new Parish("Paranhos", new Municipality("Porto"));

        // Act
        porto.addParish(p1);
        porto.addParish(p2);
        porto.addParish(p1); // Tentar adicionar duplicado

        // Assert
        assertEquals(2, porto.getParishes().size(), "Não deve permitir freguesias duplicadas.");
        assertTrue(porto.getParishes().contains(p1));

        assertThrows(IllegalArgumentException.class, () -> porto.addParish(null), "Não pode adicionar freguesia nula.");
        assertThrows(UnsupportedOperationException.class, () -> porto.getParishes().add(new Parish("Foz", new Municipality("Porto"))), "A lista deve ser unmodifiable.");
    }
}