package pt.ipp.isep.dei.controller;

import pt.ipp.isep.dei.domain.declaration.DeclarationOfInterests;
import pt.ipp.isep.dei.domain.enums.DeclarationStatus;
import pt.ipp.isep.dei.domain.user.EthicsCommitteeMember;
import pt.ipp.isep.dei.dto.DeclarationCommentDTO;
import pt.ipp.isep.dei.dto.ValidationResultDTO;
import pt.ipp.isep.dei.repository.DeclarationOfInterestsRepository;
import pt.ipp.isep.dei.repository.NotificationRepository;
import pt.ipp.isep.dei.service.DeclarationValidationService;
import pt.ipp.isep.dei.service.email.EmailNotificationService;

import java.util.List;

/**
 * Controller responsible for validating submitted declarations of interests.
 */
public class ValidateDeclarationController {

    private DeclarationOfInterestsRepository declarationRepo;
    private DeclarationValidationService service;
    private EthicsCommitteeMember currentMember;
    private DeclarationOfInterests selectedDeclaration;

    /**
     * Creates a controller for declaration validation.
     *
     * @param declarationRepo repository of declarations
     * @param currentMember ethics committee member validating the declaration
     */
    public ValidateDeclarationController(DeclarationOfInterestsRepository declarationRepo,
                                         EthicsCommitteeMember currentMember) {
        this(declarationRepo, currentMember, null, null);
    }

    public ValidateDeclarationController(DeclarationOfInterestsRepository declarationRepo,
                                         EthicsCommitteeMember currentMember,
                                         NotificationRepository notificationRepository,
                                         EmailNotificationService emailService) {
        if (declarationRepo == null)
            throw new IllegalArgumentException("Repository cannot be null.");
        if (currentMember == null)
            throw new IllegalArgumentException("Member cannot be null.");
        this.declarationRepo = declarationRepo;
        this.service         = new DeclarationValidationService(notificationRepository, emailService);
        this.currentMember   = currentMember;
    }

    /**
     * Gets all submitted declarations.
     *
     * @return list of submitted declarations
     */
    public List<DeclarationOfInterests> getSubmittedDeclarations() {
        return declarationRepo.findByStatus(DeclarationStatus.SUBMITTED);
    }

    /**
     * Gets and selects a submitted declaration by index.
     *
     * @param index declaration index
     * @return selected declaration
     */
    public DeclarationOfInterests getDeclarationDetails(int index) {
        List<DeclarationOfInterests> submetidas =
                declarationRepo.findByStatus(DeclarationStatus.SUBMITTED);
        if (index < 0 || index >= submetidas.size())
            throw new IllegalArgumentException("Invalid index: " + index);
        selectedDeclaration = submetidas.get(index);
        return selectedDeclaration;
    }

    /**
     * Validates the selected declaration as correct.
     *
     * @return validation result
     */
    public ValidationResultDTO validateAsCorrect() {
        ensureDeclarationSelected();
        ValidationResultDTO result =
                service.validateAsCorrect(selectedDeclaration, currentMember);
        selectedDeclaration = null;
        return result;
    }

    /**
     * Validates the selected declaration as incorrect.
     *
     * @param comments comments explaining the inconsistencies
     * @return validation result
     */
    public ValidationResultDTO validateAsIncorrect(List<DeclarationCommentDTO> comments) {
        ensureDeclarationSelected();
        ValidationResultDTO result =
                service.validateAsIncorrect(selectedDeclaration, comments, currentMember);
        selectedDeclaration = null;
        return result;
    }

    /**
     * Checks if a declaration was selected.
     */
    private void ensureDeclarationSelected() {
        if (selectedDeclaration == null)
            throw new IllegalStateException(
                    "No declaration selected. Call getDeclarationDetails() first.");
    }
}