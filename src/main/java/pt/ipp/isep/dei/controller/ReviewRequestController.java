package pt.ipp.isep.dei.controller;

import pt.ipp.isep.dei.domain.registration.RegistrationRequest;
import pt.ipp.isep.dei.repository.RegistrationRequestRepository;
import pt.ipp.isep.dei.repository.UserRepository;
import pt.ipp.isep.dei.service.ReviewRequestService;
import pt.ipp.isep.dei.service.email.EmailServiceFactory;

import java.util.List;

/**
 * Controller for US02 — the administrator reviews pending registration
 * requests, choosing to approve or reject each one. Selection state is kept
 * inside the controller across the steps of the use case.
 */
public class ReviewRequestController {

    private final ReviewRequestService service;
    private RegistrationRequest selectedRequest;

    /**
     * Creates the controller. The email notification provider is resolved
     * automatically from {@code config/email.properties} via {@link EmailServiceFactory} (AC2).
     *
     * @param requestRepository repository of registration requests
     * @param userRepository    user repository (where approved users are created)
     */
    public ReviewRequestController(RegistrationRequestRepository requestRepository,
                                   UserRepository userRepository) {
        this.service = new ReviewRequestService(
                requestRepository, userRepository,
                EmailServiceFactory.create());
    }

    /** Step 1: list pending requests. */
    public List<RegistrationRequest> getPendingRequests() {
        return service.getPendingRequests();
    }

    /** Step 2: select a request by its position in the pending list. */
    public RegistrationRequest selectRequest(int index) {
        List<RegistrationRequest> pending = service.getPendingRequests();
        if (index < 0 || index >= pending.size())
            throw new IndexOutOfBoundsException("Invalid request index: " + index);
        selectedRequest = pending.get(index);
        return selectedRequest;
    }

    /** Returns the currently selected request (may be null). */
    public RegistrationRequest getSelectedRequest() {
        return selectedRequest;
    }

    /** Step 3a: approve selected request (BR03). */
    public void approveSelected() {
        ensureSelected();
        service.approve(selectedRequest);
        selectedRequest = null;
    }

    /** Step 3b: reject selected request with a mandatory reason (BR12). */
    public void rejectSelected(String reason) {
        ensureSelected();
        service.reject(selectedRequest, reason);
        selectedRequest = null;
    }

    private void ensureSelected() {
        if (selectedRequest == null)
            throw new IllegalStateException(
                    "No request selected. Call selectRequest() first.");
    }
}
