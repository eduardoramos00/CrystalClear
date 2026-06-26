package pt.ipp.isep.dei.repository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import pt.ipp.isep.dei.domain.user.Administrator;
import pt.ipp.isep.dei.domain.user.Citizen;
import pt.ipp.isep.dei.domain.user.User;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for UserRepository.
 */
class UserRepositoryTest {

    private UserRepository repository;
    private User admin;
    private User citizen;

    @BeforeEach
    void setUp() {
        repository = new UserRepository();
        admin = new Administrator("Admin", "admin@test.com", "ADM123abc");
        citizen = new Citizen("Cid", "citizen@test.com", "CID123abc", "123456789");
    }

    @Test
    void ensureSaveAndFindAllWorkCorrectly() {
        repository.save(admin);
        repository.save(citizen);

        List<User> result = repository.findAll();

        assertEquals(2, result.size());
        assertTrue(result.contains(admin));
        assertTrue(result.contains(citizen));
    }

    @Test
    void ensureFindByEmailIsCaseInsensitive() {
        repository.save(admin);

        User found = repository.findByEmail("ADMIN@TEST.COM");

        assertNotNull(found);
        assertEquals(admin, found);
    }

    @Test
    void ensureFindByEmailReturnsNullIfNotFound() {
        assertNull(repository.findByEmail("unknown@test.com"));
    }

    @Test
    void ensureSaveThrowsExceptionForNullUser() {
        assertThrows(IllegalArgumentException.class, () -> repository.save(null));
    }

    @Test
    void ensureFindByEmailThrowsExceptionForInvalidInput() {
        assertThrows(IllegalArgumentException.class, () -> repository.findByEmail(null));
        assertThrows(IllegalArgumentException.class, () -> repository.findByEmail("  "));
    }
}