package pt.ipp.isep.dei.service;

import pt.ipp.isep.dei.domain.declaration.DeclarationComment;
import pt.ipp.isep.dei.domain.declaration.DeclarationOfInterests;
import pt.ipp.isep.dei.domain.declaration.item.Item;
import pt.ipp.isep.dei.domain.declaration.section.*;
import pt.ipp.isep.dei.domain.enums.DeclarationStatus;
import pt.ipp.isep.dei.domain.notification.Notification;
import pt.ipp.isep.dei.domain.user.EthicsCommitteeMember;
import pt.ipp.isep.dei.domain.user.PoliticalAgent;
import pt.ipp.isep.dei.dto.DeclarationCommentDTO;
import pt.ipp.isep.dei.dto.ValidationResultDTO;
import pt.ipp.isep.dei.repository.NotificationRepository;
import pt.ipp.isep.dei.service.email.EmailNotificationService;

import java.util.ArrayList;
import java.util.List;

public class DeclarationValidationService {

    private final NotificationRepository notificationRepository;
    private final EmailNotificationService emailService;

    public DeclarationValidationService() {
        this(null, null);
    }

    public DeclarationValidationService(NotificationRepository notificationRepository,
                                        EmailNotificationService emailService) {
        this.notificationRepository = notificationRepository;
        this.emailService = emailService;
    }

    public ValidationResultDTO validateAsCorrect(DeclarationOfInterests declaration,
                                                 EthicsCommitteeMember member) {
        ensureSubmitted(declaration);
        declaration.validateBy(member);

        notifyAndEmail(declaration, true, List.of());

        return new ValidationResultDTO(
                DeclarationStatus.VALIDATED,
                "Declaration successfully validated by " + member.getName() + ".",
                0);
    }

    public ValidationResultDTO validateAsIncorrect(DeclarationOfInterests declaration,
                                                   List<DeclarationCommentDTO> comments,
                                                   EthicsCommitteeMember member) {
        ensureSubmitted(declaration);
        if (comments == null || comments.isEmpty())
            throw new IllegalArgumentException(
                    "At least one comment is required to reject the declaration. (AC2)");

        for (DeclarationCommentDTO dto : comments) {
            declaration.addComment(
                    dto.getTargetSection(),
                    dto.getTargetItem(),
                    dto.getCommentText(),
                    member);
        }

        declaration.rejectBy(member);

        List<String> commentLines = buildCommentLines(declaration.getComments());
        notifyAndEmail(declaration, false, commentLines);

        return new ValidationResultDTO(
                DeclarationStatus.REJECTED,
                "Declaration rejected by " + member.getName() + ".",
                comments.size());
    }

    // ── internals ──────────────────────────────────────────────────────────────

    private void notifyAndEmail(DeclarationOfInterests declaration,
                                boolean validated, List<String> commentLines) {
        PoliticalAgent agent = declaration.getSubmittedBy();
        if (agent == null) return;

        String typeLabel = declaration.getDeclarationType() != null
                ? declaration.getDeclarationType().name() : "—";
        int year = declaration.getReferenceYear();

        String title = validated
                ? "Declaration Validated — " + typeLabel + " " + year
                : "Declaration Rejected — " + typeLabel + " " + year;
        String message = validated
                ? "Your declaration of interests (" + typeLabel + " " + year
                  + ") was reviewed by the Ethics Committee and validated."
                : "Your declaration of interests (" + typeLabel + " " + year
                  + ") was reviewed by the Ethics Committee and rejected. "
                  + commentLines.size() + " comment(s) were added.";

        if (notificationRepository != null) {
            Notification notif = new Notification(
                    agent, title, message, commentLines,
                    validated ? Notification.Type.DECLARATION_VALIDATED
                              : Notification.Type.DECLARATION_REJECTED);
            notificationRepository.save(notif);
        }

        if (emailService != null) {
            try {
                if (validated) {
                    emailService.sendDeclarationValidatedNotification(
                            agent.getEmail(), agent.getName(), typeLabel, year,
                            declaration.getSubmissionDate());
                } else {
                    emailService.sendDeclarationRejectedNotification(
                            agent.getEmail(), agent.getName(), typeLabel, year,
                            commentLines, declaration.getSubmissionDate());
                }
            } catch (Exception e) {
                System.err.println("[DeclarationValidationService] Email failed: " + e.getMessage());
            }
        }
    }

    private List<String> buildCommentLines(List<DeclarationComment> comments) {
        List<String> lines = new ArrayList<>();
        if (comments == null) return lines;
        for (DeclarationComment c : comments) {
            String target;
            if (c.getTargetSection() != null) {
                target = "[" + sectionLabel(c.getTargetSection()) + "]";
            } else if (c.getTargetItem() != null) {
                target = "[" + c.getTargetItem().getClass().getSimpleName() + ": "
                        + c.getTargetItem().toString() + "]";
            } else {
                target = "[—]";
            }
            lines.add(target + " " + c.getText());
        }
        return lines;
    }

    private String sectionLabel(Section section) {
        if (section instanceof ProfessionalPositionSection) return "Professional Positions";
        if (section instanceof IncomeSection)               return "Income";
        if (section instanceof AssetSection)                return "Assets";
        if (section instanceof BusinessParticipationSection) return "Business Participations";
        if (section instanceof HouseholdSection)            return "Household";
        return section.getClass().getSimpleName();
    }

    private void ensureSubmitted(DeclarationOfInterests declaration) {
        if (declaration == null)
            throw new IllegalArgumentException("The declaration cannot be null.");
        if (declaration.getStatus() != DeclarationStatus.SUBMITTED)
            throw new IllegalStateException(
                    "Only declarations with status SUBMITTED can be validated or rejected.");
    }
}
