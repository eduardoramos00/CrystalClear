package pt.ipp.isep.dei.repository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class AuthenticationRepositoryTest {

    private AuthenticationRepository repository;

    @BeforeEach
    void setUp() {
        repository = new AuthenticationRepository();
    }

    @Test
    void ensureAddUserRoleDoesNotThrowException() {
        // Testa se o adapter consegue comunicar com a biblioteca externa
        boolean result = repository.addUserRole("TEST_ROLE", "Test Description");
        assertTrue(result);
    }

    @Test
    void ensureDoLoginReturnsFalseForUnknownUser() {
        boolean result = repository.doLogin("invalid@test.com", "WrongPass123");
        assertFalse(result);
    }
}