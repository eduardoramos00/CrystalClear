package pt.ipp.isep.dei.domain.declaration.item;

import org.junit.jupiter.api.Test;
import pt.ipp.isep.dei.domain.enums.InstitutionType;
import pt.ipp.isep.dei.domain.enums.PositionType;
import pt.ipp.isep.dei.domain.institution.Function;
import pt.ipp.isep.dei.domain.institution.Institution;
import pt.ipp.isep.dei.domain.utils.Money;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ProfessionalPositionItemTest {

    @Test
    void ensureFunctionsListCannotBeEmpty() {
        Institution inst = new Institution("Gov", InstitutionType.INSTITUTE);
        Money pay = new Money(3000, "EUR");

        assertThrows(IllegalArgumentException.class, () -> {
            new ProfessionalPositionItem(PositionType.PUBLIC, inst, new ArrayList<>(), LocalDate.now(), null, pay);
        }, "A lista de funções não pode estar vazia.");
    }

    @Test
    void ensureValidPositionIsCreatedAndFunctionsAreEncapsulated() {
        Institution inst = new Institution("Gov", InstitutionType.INSTITUTE);
        Money pay = new Money(3000, "EUR");
        List<Function> funcs = new ArrayList<>();
        funcs.add(new Function("Diretor"));

        ProfessionalPositionItem position = new ProfessionalPositionItem(PositionType.PUBLIC, inst, funcs, LocalDate.now(), null, pay);

        // Modificar a lista original não deve afetar a lista interna do objeto (Encapsulamento Defensivo)
        funcs.add(new Function("Consultor"));

        assertEquals(1, position.getFunctions().size(), "A lista interna deve estar protegida de alterações externas.");
    }
}