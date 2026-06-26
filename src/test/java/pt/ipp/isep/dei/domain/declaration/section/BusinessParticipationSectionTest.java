package pt.ipp.isep.dei.domain.declaration.section;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import pt.ipp.isep.dei.domain.declaration.item.BusinessParticipationItem;
import pt.ipp.isep.dei.domain.enums.InstitutionType;
import pt.ipp.isep.dei.domain.enums.ParticipationType;
import pt.ipp.isep.dei.domain.institution.Institution;
import pt.ipp.isep.dei.domain.utils.Money;

import static org.junit.jupiter.api.Assertions.*;

class BusinessParticipationSectionTest {

    private BusinessParticipationSection section;
    private Institution company;

    @BeforeEach
    void setUp() {
        section = new BusinessParticipationSection();
        company = new Institution("Empresa Teste", InstitutionType.COMPANY);
    }

    @Test
    void ensureSectionStartsEmpty_BR10() {
        assertTrue(section.isEmpty());
        assertEquals(0.0, section.getTotalAcquisitionCost().getAmount());
        assertEquals(0.0, section.getTotalMarketValue().getAmount());
    }

    @Test
    void ensureCannotAddNullItem() {
        assertThrows(IllegalArgumentException.class, () -> section.addItem(null));
    }

    @Test
    void ensureTotalsAreCorrectlyCalculated() {
        // Participação 1: Custo 1000, Mercado 1500
        section.addItem(new BusinessParticipationItem(company, ParticipationType.SHARE, null, new Money(1000, "EUR"), new Money(1500, "EUR")));
        // Participação 2: Custo 2000, Mercado 1800
        section.addItem(new BusinessParticipationItem(company, ParticipationType.QUOTA, 50.0, new Money(2000, "EUR"), new Money(1800, "EUR")));

        assertEquals(3000.0, section.getTotalAcquisitionCost().getAmount(), "O custo de aquisição total falhou.");
        assertEquals(3300.0, section.getTotalMarketValue().getAmount(), "O valor de mercado total falhou.");
    }
}