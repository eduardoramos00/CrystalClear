package pt.ipp.isep.dei.domain.notification;

import pt.ipp.isep.dei.domain.user.User;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDate;
import java.util.Collections;
import java.util.List;

public class Notification implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    public enum Type {
        COMPLAINT_VALID,
        COMPLAINT_INVALID,
        DECLARATION_VALIDATED,
        DECLARATION_REJECTED
    }

    private final User recipient;
    private final String title;
    private final String message;
    private final List<String> detailLines; // comments/reasons rendered as bullet points
    private final LocalDate createdAt;
    private final Type type;
    private boolean read;

    public Notification(User recipient, String title, String message,
                        List<String> detailLines, Type type) {
        if (recipient == null)  throw new IllegalArgumentException("Recipient cannot be null.");
        if (title == null || title.isBlank()) throw new IllegalArgumentException("Title cannot be blank.");
        if (message == null || message.isBlank()) throw new IllegalArgumentException("Message cannot be blank.");
        this.recipient   = recipient;
        this.title       = title;
        this.message     = message;
        this.detailLines = (detailLines != null) ? List.copyOf(detailLines) : List.of();
        this.type        = type;
        this.createdAt   = LocalDate.now();
        this.read        = false;
    }

    public User getRecipient()              { return recipient; }
    public String getTitle()                { return title; }
    public String getMessage()              { return message; }
    public List<String> getDetailLines()    { return Collections.unmodifiableList(detailLines); }
    public LocalDate getCreatedAt()         { return createdAt; }
    public Type getType()                   { return type; }
    public boolean isRead()                 { return read; }
    public void markAsRead()                { this.read = true; }
}
