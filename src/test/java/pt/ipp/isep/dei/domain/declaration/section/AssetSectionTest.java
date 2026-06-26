package pt.ipp.isep.dei.domain.declaration.section;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import pt.ipp.isep.dei.domain.declaration.item.RealEstate;
import pt.ipp.isep.dei.domain.enums.AssetType;
import pt.ipp.isep.dei.domain.institution.Municipality;
import pt.ipp.isep.dei.domain.utils.Money;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class AssetSectionTest {

    private AssetSection section;

    @BeforeEach
    void setUp() {
        section = new AssetSection();
    }

    @Test
    void ensureSectionStartsEmpty_BR10() {
        assertTrue(section.isEmpty(), "A secção deve começar vazia (BR10).");
        assertEquals(0, section.getItems().size());
        assertEquals(0.0, section.getTotalEstimatedValue().getAmount(), "O valor total de uma secção vazia deve ser 0.");
    }

    @Test
    void ensureCannotAddNullItem() {
        assertThrows(IllegalArgumentException.class, () -> section.addItem(null), "Não deve ser possível adicionar um null.");
    }

    @Test
    void ensureGetItemsIsUnmodifiable() {
        RealEstate estate = createDummyEstate(100);
        section.addItem(estate);

        assertThrows(UnsupportedOperationException.class, () -> {
            section.getItems().add(createDummyEstate(200));
        }, "A lista retornada deve ser unmodifiable para proteger o encapsulamento.");
    }

    @Test
    void ensureTotalEstimatedValueIsCorrectlyCalculated() {
        section.addItem(createDummyEstate(1500.50));
        section.addItem(createDummyEstate(2000.25));

        assertEquals(3500.75, section.getTotalEstimatedValue().getAmount(), "A soma dos valores estimados está incorreta.");
        assertFalse(section.isEmpty());
    }

    private RealEstate createDummyEstate(double amount) {
        return new RealEstate("Imóvel Teste", AssetType.URBAN, "Rua",
                new Municipality("Porto"), null, new Money(amount, "EUR"), LocalDate.now());
    }
}