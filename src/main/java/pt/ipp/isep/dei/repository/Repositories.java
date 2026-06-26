package pt.ipp.isep.dei.repository;

import java.io.Serial;
import java.io.Serializable;

/**
 * Inspired on <a href="https://refactoring.guru/design-patterns/singleton/java/example">...</a>
 * <p>
 * The Repositories class works as a Singleton. It defines the getInstance method that serves as an alternative
 * to the constructor and lets client classes access the same instance of this class over and over.
 */
public class Repositories implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private static Repositories instance;
    private final AuthenticationRepository authenticationRepository;
    private final RegistrationRequestRepository registrationRequestRepository;
    private final InstitutionRepository institutionRepository;
    private final UserRepository userRepository;
    private final FunctionRepository functionRepository;
    private final DeclarationOfInterestsRepository declarationOfInterestsRepository;
    private final PoliticalAgentRepository politicalAgentRepository;
    private final ComplaintRepository complaintRepository;
    private final MunicipalityRepository municipalityRepository;
    private final ParishRepository parishRepository;
    private NotificationRepository notificationRepository;

    /**
     * The Singleton's constructor should always be private to prevent direct construction calls with the new operator.
     */
    private Repositories() {
        authenticationRepository = new AuthenticationRepository();
        registrationRequestRepository = new RegistrationRequestRepository();
        institutionRepository = new InstitutionRepository();
        userRepository = new UserRepository();
        this.functionRepository = new FunctionRepository();
        this.declarationOfInterestsRepository = new DeclarationOfInterestsRepository();
        this.politicalAgentRepository = new PoliticalAgentRepository(userRepository);
        this.complaintRepository = new ComplaintRepository();
        this.municipalityRepository = new MunicipalityRepository();
        this.parishRepository = new ParishRepository();
        this.notificationRepository = new NotificationRepository();
    }

    private void readObject(java.io.ObjectInputStream in)
            throws java.io.IOException, ClassNotFoundException {
        in.defaultReadObject();
        if (notificationRepository == null) notificationRepository = new NotificationRepository();
    }

    /**
     * This is the static method that controls the access to the singleton instance.
     * On the first run, it creates a singleton object and places it into the static attribute.
     * On subsequent runs, it returns the existing object stored in the static attribute.
     */
    public static Repositories getInstance() {
        if (instance == null) {
            synchronized (Repositories.class) {
                instance = new Repositories();
            }
        }
        return instance;
    }

    /**
     * Replaces the current singleton instance with a previously serialized one.
     * Must be called immediately after {@link PersistenceManager#load()} returns
     * a non-null result, before any other component accesses the repositories.
     *
     * @param loaded the deserialized Repositories instance
     * @throws IllegalArgumentException if loaded is null
     */
    public static void setInstance(Repositories loaded) {
        if (loaded == null)
            throw new IllegalArgumentException("Loaded repositories cannot be null.");
        instance = loaded;
    }

    /**
     * @return shared {@link AuthenticationRepository} instance.
     */
    public AuthenticationRepository getAuthenticationRepository() {
        return authenticationRepository;
    }

    /**
     * @return shared {@link RegistrationRequestRepository} instance.
     */
    public RegistrationRequestRepository getRegistrationRequestRepository() {
        return registrationRequestRepository;
    }

    /**
     * @return shared {@link InstitutionRepository} instance.
     */
    public InstitutionRepository getInstitutionRepository() {
        return institutionRepository;
    }

    /**
     * @return shared {@link UserRepository} instance.
     */
    public UserRepository getUserRepository() {
        return userRepository;
    }

    /**
     * @return shared {@link FunctionRepository} instance.
     */
    public FunctionRepository getFunctionRepository() {
        return functionRepository;
    }

    /**
     * @return shared {@link DeclarationOfInterestsRepository} instance.
     */
    public DeclarationOfInterestsRepository getDeclarationOfInterestsRepository() {
        return declarationOfInterestsRepository;
    }

    /**
     * @return shared {@link PoliticalAgentRepository} instance (typed view).
     */
    public PoliticalAgentRepository getPoliticalAgentRepository() {
        return politicalAgentRepository;
    }

    /**
     * @return shared {@link ComplaintRepository} instance.
     */
    public ComplaintRepository getComplaintRepository() {
        return complaintRepository;
    }

    /**
     * @return shared {@link MunicipalityRepository} instance.
     */
    public MunicipalityRepository getMunicipalityRepository() {
        return municipalityRepository;
    }

    /**
     * @return shared {@link ParishRepository} instance.
     */
    public ParishRepository getParishRepository() {
        return parishRepository;
    }

    /**
     * @return shared {@link NotificationRepository} instance.
     */
    public NotificationRepository getNotificationRepository() {
        return notificationRepository;
    }
}