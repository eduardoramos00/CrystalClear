package pt.ipp.isep.dei.dto;

import org.junit.jupiter.api.Test;
import pt.ipp.isep.dei.domain.declaration.item.AssetItem;
import pt.ipp.isep.dei.domain.declaration.item.IncomeItem;
import pt.ipp.isep.dei.domain.enums.IncomeSource;
import pt.ipp.isep.dei.domain.utils.Money;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class IntegratedSituationDTOTest {

    @Test
    void ensureReferenceDateCannotBeNull() {
        assertThrows(IllegalArgumentException.class, () -> {
            new IntegratedSituationDTO("Agent", "123", null, null, null, null, null, null, 0);
        }, "A data de referência é obrigatória.");
    }

    @Test
    void ensureNullListsAreConvertedToEmptyLists() {
        // Act: Passamos null para todas as listas
        IntegratedSituationDTO dto = new IntegratedSituationDTO("Agent", "123", LocalDate.now(), null, null, null, null, null, 0);

        // Assert: Nenhuma deve ser null, devem ser listas vazias
        assertNotNull(dto.getActivePositions());
        assertNotNull(dto.getActiveIncomes());
        assertNotNull(dto.getActiveAssets());
        assertNotNull(dto.getActiveParticipations());
        assertTrue(dto.isEmpty(), "O DTO deveria estar vazio.");
    }

    @Test
    void ensureTotalCalculationsAreCorrect() {
        // Arrange
        List<IncomeItem> incomes = new ArrayList<>();
        incomes.add(new IncomeItem(new Money(1000, "EUR"), "Salário", IncomeSource.OTHER, null, LocalDate.now(), null));
        incomes.add(new IncomeItem(new Money(500, "EUR"), "Renda", IncomeSource.RENTAL, null, LocalDate.now(), null));

        // Act
        IntegratedSituationDTO dto = new IntegratedSituationDTO("Agent", "123", LocalDate.now(), null, incomes, null, null, null, 1);

        // Assert
        assertEquals(1500.0, dto.getTotalIncomeAmount(), "A soma dos rendimentos deve ser 1500.");
        assertFalse(dto.isEmpty(), "O DTO não deveria estar vazio pois tem rendimentos.");
    }
}