package pt.ipp.isep.dei.domain.mandate;

import org.junit.jupiter.api.Test;
import pt.ipp.isep.dei.domain.enums.InstitutionType;
import pt.ipp.isep.dei.domain.enums.PoliticalRole;
import pt.ipp.isep.dei.domain.institution.Institution;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class MandateTest {

    @Test
    void ensureMandatoryFieldsAreValidated() {
        Institution parlamento = new Institution("Assembleia da República", InstitutionType.PARLIAMENT);
        assertThrows(IllegalArgumentException.class, () -> {
            new Mandate(null, PoliticalRole.DEPUTY, parlamento, "Desc");
        });
        assertThrows(IllegalArgumentException.class, () -> {
            new Mandate(LocalDate.now(), null, parlamento, "Desc");
        });
        assertThrows(IllegalArgumentException.class, () -> {
            new Mandate(LocalDate.now(), PoliticalRole.DEPUTY, null, "Desc");
        });
    }

    @Test
    void ensureDescriptionIsNormalized() {
        Institution parlamento = new Institution("Assembleia da República", InstitutionType.PARLIAMENT);
        Mandate m = new Mandate(LocalDate.now(), PoliticalRole.DEPUTY, parlamento, "   ");
        assertNull(m.getDescription(), "Strings vazias devem ser convertidas para null.");
    }

    @Test
    void ensureMandateStartsActive() {
        Institution parlamento = new Institution("Assembleia da República", InstitutionType.PARLIAMENT);
        Mandate m = new Mandate(LocalDate.now(), PoliticalRole.DEPUTY, parlamento, null);
        assertTrue(m.isActive());
        assertNull(m.getEndDate());
    }

    @Test
    void ensureTerminateValidatesChronology() {
        Institution parlamento = new Institution("Assembleia da República", InstitutionType.PARLIAMENT);
        LocalDate start = LocalDate.of(2020, 1, 1);
        Mandate m = new Mandate(start, PoliticalRole.DEPUTY, parlamento, null);

        // Terminar com data anterior ao início
        assertThrows(IllegalArgumentException.class, () -> {
            m.terminate(LocalDate.of(2019, 12, 31));
        });

        // Terminar com sucesso
        m.terminate(LocalDate.of(2024, 1, 1));
        assertFalse(m.isActive());

        // Terminar um mandato já terminado
        assertThrows(IllegalStateException.class, () -> {
            m.terminate(LocalDate.of(2024, 2, 1));
        });
    }

    @Test
    void ensureIsActiveOnWorksCorrectly_BR06() {
        Institution parlamento = new Institution("Assembleia da República", InstitutionType.PARLIAMENT);
        LocalDate start = LocalDate.of(2020, 1, 1);
        Mandate m = new Mandate(start, PoliticalRole.DEPUTY, parlamento, null);

        assertFalse(m.isActiveOn(LocalDate.of(2019, 12, 31)), "Antes do início.");
        assertTrue(m.isActiveOn(LocalDate.of(2022, 1, 1)), "Durante o mandato ativo.");

        m.terminate(LocalDate.of(2024, 1, 1));

        assertTrue(m.isActiveOn(LocalDate.of(2024, 1, 1)), "No exato dia do fim.");
        assertFalse(m.isActiveOn(LocalDate.of(2024, 1, 2)), "Depois do fim.");
    }
}