package pt.ipp.isep.dei.domain.declaration;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import pt.ipp.isep.dei.domain.declaration.item.RealEstate;
import pt.ipp.isep.dei.domain.declaration.section.AssetSection;
import pt.ipp.isep.dei.domain.enums.AssetType;
import pt.ipp.isep.dei.domain.institution.Municipality;
import pt.ipp.isep.dei.domain.user.EthicsCommitteeMember;
import pt.ipp.isep.dei.domain.utils.Money;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class DeclarationCommentTest {

    private EthicsCommitteeMember author;
    private AssetSection section;
    private RealEstate item;

    @BeforeEach
    void setUp() {
        author = new EthicsCommitteeMember("Ana", "ana@isep.pt", "ANA123abc");
        section = new AssetSection();
        item = new RealEstate("Casa", AssetType.URBAN, "Rua", new Municipality("Porto"), null, new Money(100, "EUR"), LocalDate.now());
    }

    @Test
    void ensureCommentValidatesBR21_TargetExclusivity() {
        // Sem alvo
        assertThrows(IllegalArgumentException.class, () -> {
            new DeclarationComment("Texto", author, null, null);
        }, "A BR21 obriga a um alvo.");

        // Dois alvos simultâneos
        assertThrows(IllegalArgumentException.class, () -> {
            new DeclarationComment("Texto", author, section, item);
        }, "A BR21 proíbe dois alvos simultâneos.");

        // Sucesso: Apenas secção
        DeclarationComment c1 = new DeclarationComment("Texto", author, section, null);
        assertNotNull(c1.getTargetSection());

        // Sucesso: Apenas item
        DeclarationComment c2 = new DeclarationComment("Texto", author, null, item);
        assertNotNull(c2.getTargetItem());
    }
}