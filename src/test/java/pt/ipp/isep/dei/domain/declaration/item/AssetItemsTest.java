package pt.ipp.isep.dei.domain.declaration.item;

import org.junit.jupiter.api.Test;
import pt.ipp.isep.dei.domain.enums.AssetType;
import pt.ipp.isep.dei.domain.enums.VehicleType;
import pt.ipp.isep.dei.domain.institution.Municipality;
import pt.ipp.isep.dei.domain.institution.Parish;
import pt.ipp.isep.dei.domain.utils.Money;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class AssetItemsTest {

    private final Money validMoney = new Money(10000, "EUR");
    private final LocalDate validDate = LocalDate.now();
    private final Municipality validMunicipality = new Municipality("Porto");
    private final Parish validParish = new Parish("Cedofeita", new Municipality("Porto"));

    // --- Testes baseados no AssetItem (Superclasse) ---

    @Test
    void ensureAssetItemValidatesNullValueAndDate() {
        assertThrows(IllegalArgumentException.class, () -> {
            new RealEstate("Casa", AssetType.URBAN, "Rua A", validMunicipality, validParish, null, validDate);
        }, "Estimated value cannot be null.");

        assertThrows(IllegalArgumentException.class, () -> {
            new Vehicle("Carro", VehicleType.CAR, "AA-00-AA", validMoney, null);
        }, "Acquisition date cannot be null.");
    }

    @Test
    void ensureAssetItemSetterValidatesNull() {
        Vehicle car = new Vehicle("Carro", VehicleType.CAR, "AA-00-AA", validMoney, validDate);

        assertThrows(IllegalArgumentException.class, () -> {
            car.setEstimatedValue(null);
        }, "Setter de estimated value não pode aceitar null.");
    }

    // --- Testes específicos de RealEstate ---

    @Test
    void ensureRealEstateValidatesMandatoryFields() {
        assertThrows(IllegalArgumentException.class, () -> {
            new RealEstate(" ", AssetType.URBAN, "Rua", validMunicipality, validParish, validMoney, validDate);
        }, "Description cannot be blank.");

        assertThrows(IllegalArgumentException.class, () -> {
            new RealEstate("Casa", null, "Rua", validMunicipality, validParish, validMoney, validDate);
        }, "AssetType cannot be null.");
    }

    @Test
    void ensureRealEstateCanBeCreatedWithoutParish() {
        RealEstate estate = new RealEstate("Terreno", AssetType.RURAL, "Rua B", validMunicipality, null, validMoney, validDate);
        assertNotNull(estate);
        assertNull(estate.getParish());
    }

    // --- Testes específicos de Vehicle ---

    @Test
    void ensureVehicleValidatesMandatoryFields() {
        assertThrows(IllegalArgumentException.class, () -> {
            new Vehicle("Carro", null, "AA-00", validMoney, validDate);
        }, "Vehicle type cannot be null.");

        assertThrows(IllegalArgumentException.class, () -> {
            new Vehicle("Carro", VehicleType.CAR, "  ", validMoney, validDate);
        }, "License plate cannot be blank.");
    }
}