package pt.ipp.isep.dei.dto;

import org.junit.jupiter.api.Test;
import pt.ipp.isep.dei.domain.declaration.item.RealEstate;
import pt.ipp.isep.dei.domain.enums.AssetType;
import pt.ipp.isep.dei.domain.institution.Municipality;
import pt.ipp.isep.dei.domain.institution.Parish;
import pt.ipp.isep.dei.domain.declaration.section.AssetSection;
import pt.ipp.isep.dei.domain.utils.Money;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class DeclarationCommentDTOTest {

    @Test
    void ensureTargetMustBeProvided() {
        assertThrows(IllegalArgumentException.class, () -> {
            new DeclarationCommentDTO(null, null, "Comentário válido");
        }, "A BR21 obriga a ter pelo menos um target (Section ou Item).");
    }

    @Test
    void ensureCannotHaveBothSectionAndItem() {
        // Arrange: Criamos objetos reais em vez de mocks
        AssetSection realSection = new AssetSection();
        RealEstate realItem = new RealEstate(
                "Casa", AssetType.URBAN, "Rua A", new Municipality("Porto"),
                new Parish("Centro", new Municipality("Porto")), new Money(100, "EUR"), LocalDate.now()
        );

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> {
            new DeclarationCommentDTO(realSection, realItem, "Comentário válido");
        }, "A BR21 proíbe ter um target Section e Item ao mesmo tempo.");
    }

    @Test
    void ensureCommentTextCannotBeBlank() {
        AssetSection realSection = new AssetSection();

        assertThrows(IllegalArgumentException.class, () -> {
            new DeclarationCommentDTO(realSection, null, "   ");
        }, "O texto do comentário não pode ser vazio.");
    }
}