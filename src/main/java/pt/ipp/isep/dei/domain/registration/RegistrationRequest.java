package pt.ipp.isep.dei.domain.registration;

import pt.ipp.isep.dei.domain.enums.RegistrationRequestStatus;
import pt.ipp.isep.dei.domain.enums.UserRole;
import pt.ipp.isep.dei.domain.user.User;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDate;

/**
 * Abstract base class representing a request submitted by a future user
 * to be registered on the platform with a specific role.
 * <p>
 * Enforces Business Rule 03 (BR03): When APPROVED, the system creates the corresponding User subclass.
 * Enforces Business Rule 12 (BR12): A rejectionReason is mandatory when the status is REJECTED.
 * </p>
 */
public abstract class RegistrationRequest implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private final String name;
    private final String email;
    private final String password;
    private final UserRole role;
    private final LocalDate requestedAt;

    private RegistrationRequestStatus status;
    private LocalDate processedAt; // null while PENDING
    private String rejectionReason; // null unless REJECTED

    /**
     * Constructs the base components of a registration request.
     *
     * @param name     The applicant's full name.
     * @param email    The applicant's email address.
     * @param password The applicant's desired password.
     * @param role     The requested user role.
     * @throws IllegalArgumentException If any of the fields are null/blank, or if the password fails validation.
     */
    public RegistrationRequest(String name, String email, String password, UserRole role) {
        if (name == null || name.isBlank())
            throw new IllegalArgumentException("Name must not be null or blank.");
        if (email == null || email.isBlank())
            throw new IllegalArgumentException("Email must not be null or blank.");
        if (role == null)
            throw new IllegalArgumentException("Role must not be null.");

        User.validatePassword(password);

        this.name = name;
        this.email = email;
        this.password = password;
        this.role = role;
        this.requestedAt = LocalDate.now();

        this.status = RegistrationRequestStatus.PENDING;  // always starts as PENDING
        this.processedAt = null;
        this.rejectionReason = null;
    }

    // --- Methods ---

    /**
     * Approves this registration request (BR03).
     * The processing date is officially recorded as today.
     *
     * @throws IllegalStateException If the request is no longer PENDING.
     */
    public void approve() {
        ensureIsPending();
        this.status = RegistrationRequestStatus.APPROVED;
        this.processedAt = LocalDate.now();
    }

    /**
     * Rejects this registration request (BR12).
     * A formal justification for the rejection must be provided.
     *
     * @param reason The formal reason for rejection.
     * @throws IllegalArgumentException If the rejection reason is null or blank.
     * @throws IllegalStateException    If the request is no longer PENDING.
     */
    public void reject(String reason) {
        ensureIsPending();
        if (reason == null || reason.isBlank())
            throw new IllegalArgumentException("Rejection reason is mandatory when rejecting a request.");

        this.status = RegistrationRequestStatus.REJECTED;
        this.processedAt = LocalDate.now();
        this.rejectionReason = reason;
    }

    /**
     * Checks if this request is still awaiting a decision from the Administrator.
     *
     * @return true if the status is PENDING, false otherwise.
     */
    public boolean isPending() {
        return status == RegistrationRequestStatus.PENDING;
    }

    /**
     * Internal guard method to prevent modification of requests that have
     * already been processed (approved or rejected).
     *
     * @throws IllegalStateException If the request is no longer PENDING.
     */
    private void ensureIsPending() {
        if (!isPending()) {
            throw new IllegalStateException("This request has already been processed.");
        }
    }

    // --- Getters ---

    /**
     * Retrieves the applicant's full name.
     *
     * @return The name of the person requesting registration.
     */
    public String getName() {
        return name;
    }

    /**
     * Retrieves the applicant's email address.
     *
     * @return The email associated with the request.
     */
    public String getEmail() {
        return email;
    }

    /**
     * Retrieves the applicant's desired password.
     * Note: This returns the plain text password provided during registration.
     *
     * @return The password string.
     */
    public String getPassword() {
        return password;
    }

    /**
     * Retrieves the specific platform role being requested.
     *
     * @return The requested UserRole.
     */
    public UserRole getRole() {
        return role;
    }

    /**
     * Retrieves the current processing status of the registration request.
     *
     * @return The RegistrationRequestStatus.
     */
    public RegistrationRequestStatus getStatus() {
        return status;
    }

    /**
     * Retrieves the date the registration request was originally submitted.
     *
     * @return The submission date.
     */
    public LocalDate getRequestedAt() {
        return requestedAt;
    }

    /**
     * Retrieves the date the request was processed (approved or rejected).
     *
     * @return The processing date, or null if the request is still pending.
     */
    public LocalDate getProcessedAt() {
        return processedAt;
    }

    /**
     * Retrieves the justification provided if the request was rejected.
     *
     * @return The rejection reason, or null if not rejected.
     */
    public String getRejectionReason() {
        return rejectionReason;
    }

    @Override
    public String toString() {
        return String.format("RegistrationRequest{name='%s', role=%s, status=%s, requestedAt=%s}",
                name, role, status, requestedAt);
    }
}