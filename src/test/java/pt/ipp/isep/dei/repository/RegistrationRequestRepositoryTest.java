package pt.ipp.isep.dei.repository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import pt.ipp.isep.dei.domain.registration.CitizenRegistrationRequest;
import pt.ipp.isep.dei.domain.registration.RegistrationRequest;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class RegistrationRequestRepositoryTest {

    private RegistrationRequestRepository repository;
    private RegistrationRequest request;

    @BeforeEach
    void setUp() {
        repository = new RegistrationRequestRepository();
        request = new CitizenRegistrationRequest("Joao", "joao@test.com", "JOA123abc", "123456789");
    }

    @Test
    void ensureSaveAndFindPendingWork() {
        repository.save(request);

        List<RegistrationRequest> pending = repository.findPending();

        assertEquals(1, pending.size());
        assertEquals(request, pending.get(0));
    }

    @Test
    void ensureFindPendingIgnoresProcessedRequests() {
        repository.save(request);
        request.approve(); // Muda status para APPROVED

        List<RegistrationRequest> pending = repository.findPending();

        assertTrue(pending.isEmpty());
    }
}