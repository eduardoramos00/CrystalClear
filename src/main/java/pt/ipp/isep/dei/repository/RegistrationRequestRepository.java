package pt.ipp.isep.dei.repository;

import pt.ipp.isep.dei.domain.enums.RegistrationRequestStatus;
import pt.ipp.isep.dei.domain.registration.RegistrationRequest;

import java.io.Serial;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * In-memory repository of {@link RegistrationRequest}. Supports the storage
 * step of US01 and the pending-list retrieval used in US02 for assessment.
 */
public class RegistrationRequestRepository implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private final List<RegistrationRequest> requests = new ArrayList<RegistrationRequest>();

    /**
     * Persists a registration request.
     *
     * @param request request to save
     */
    public void save(RegistrationRequest request) {
        if (request == null)
            throw new IllegalArgumentException("Request cannot be null.");
        requests.add(request);
    }

    /**
     * @return a snapshot copy of every stored registration request.
     */
    public List<RegistrationRequest> findAll() {
        return new ArrayList<RegistrationRequest>(requests);
    }

    /**
     * @return the requests still awaiting an administrator decision
     *         ({@link RegistrationRequestStatus#PENDING}).
     */
    public List<RegistrationRequest> findPending() {
        List<RegistrationRequest> result = new ArrayList<RegistrationRequest>();
        for (RegistrationRequest request : requests) {
            if (request.getStatus() == RegistrationRequestStatus.PENDING)
                result.add(request);
        }
        return result;
    }
}
