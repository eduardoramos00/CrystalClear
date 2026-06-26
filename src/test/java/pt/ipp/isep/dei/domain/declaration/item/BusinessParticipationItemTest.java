package pt.ipp.isep.dei.domain.declaration.item;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import pt.ipp.isep.dei.domain.enums.InstitutionType;
import pt.ipp.isep.dei.domain.enums.ParticipationType;
import pt.ipp.isep.dei.domain.institution.Institution;
import pt.ipp.isep.dei.domain.utils.Money;

import static org.junit.jupiter.api.Assertions.*;

class BusinessParticipationItemTest {

    private Institution company;
    private Institution nonCompanyInstitution;
    private Money cost;
    private Money market;

    @BeforeEach
    void setUp() {
        company = new Institution("TechCorp", InstitutionType.COMPANY);
        nonCompanyInstitution = new Institution("Associação de Moradores", InstitutionType.ASSOCIATION);

        cost = new Money(5000, "EUR");
        market = new Money(6000, "EUR");
    }

    @Test
    void ensureInstitutionMustBeACompany_BR02() {
        assertThrows(IllegalArgumentException.class, () -> {
            new BusinessParticipationItem(nonCompanyInstitution, ParticipationType.SHARE, null, cost, market);
        }, "A BR02 obriga a que a instituição seja do tipo COMPANY.");
    }

    @Test
    void ensureQuotaRequiresPercentage_BR11() {
        assertThrows(IllegalArgumentException.class, () -> {
            new BusinessParticipationItem(company, ParticipationType.QUOTA, null, cost, market);
        }, "A BR11 obriga a indicar a percentagem para participações do tipo QUOTA.");
    }

    @Test
    void ensureNonQuotaRejectsPercentage_BR11() {
        assertThrows(IllegalArgumentException.class, () -> {
            new BusinessParticipationItem(company, ParticipationType.SHARE, 50.0, cost, market);
        }, "A BR11 proíbe indicar percentagem em participações que não sejam QUOTA.");
    }

    @Test
    void ensurePercentageIsWithinBounds() {
        assertThrows(IllegalArgumentException.class, () -> {
            new BusinessParticipationItem(company, ParticipationType.QUOTA, 105.0, cost, market);
        }, "Percentagem não pode ser superior a 100.");

        assertThrows(IllegalArgumentException.class, () -> {
            new BusinessParticipationItem(company, ParticipationType.QUOTA, -5.0, cost, market);
        }, "Percentagem não pode ser negativa.");
    }

    @Test
    void ensureValidParticipationIsCreatedSuccessfully() {
        BusinessParticipationItem item = new BusinessParticipationItem(company, ParticipationType.QUOTA, 25.5, cost, market);
        assertEquals(25.5, item.getPercentageStake());
        assertEquals(InstitutionType.COMPANY, item.getInstitution().getInstitutionType());
    }
}