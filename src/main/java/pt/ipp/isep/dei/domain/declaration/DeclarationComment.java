package pt.ipp.isep.dei.domain.declaration;

import pt.ipp.isep.dei.domain.declaration.item.Item;
import pt.ipp.isep.dei.domain.declaration.section.Section;
import pt.ipp.isep.dei.domain.user.EthicsCommitteeMember;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDate;

/**
 * Represents an administrative comment or note made by an Ethics Committee Member
 * during the validation or rejection process of a Declaration of Interests.
 * <p>
 * Enforces Business Rule 21 (BR21): A comment must target either an entire
 * {@link Section} or a specific {@link Item}, but never both or neither simultaneously.
 * </p>
 */
public class DeclarationComment implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private final String text;
    private final LocalDate createdAt;
    private final EthicsCommitteeMember author;
    private final Section targetSection;
    private final Item targetItem;

    /**
     * Constructs a new declaration comment.
     *
     * @param text          The text content of the comment.
     * @param author        The Ethics Committee Member who authored the comment.
     * @param targetSection The section this comment targets (can be null if targeting an item).
     * @param targetItem    The item this comment targets (can be null if targeting a section).
     * @throws IllegalArgumentException If the text is blank, the author is null, or if the
     * targeting parameters violate BR21 (must target exactly one).
     */
    public DeclarationComment(String text, EthicsCommitteeMember author, Section targetSection, Item targetItem) {
        if (text == null || text.isBlank()) {
            throw new IllegalArgumentException("The comment text cannot be blank.");
        }
        if (author == null) {
            throw new IllegalArgumentException("The Ethics Committee Member cannot be null.");
        }

        if (targetSection == null && targetItem == null) {
            throw new IllegalArgumentException("The comment must refer to either a section or an item. (BR21)");
        }
        if (targetSection != null && targetItem != null) {
            throw new IllegalArgumentException("The comment cannot refer to a section and an item at the same time. (BR21)");
        }

        this.text = text;
        this.author = author;
        this.targetSection = targetSection;
        this.targetItem = targetItem;
        this.createdAt = LocalDate.now();
    }

    /**
     * Retrieves the text content of the comment.
     *
     * @return The comment text.
     */
    public String getText() {
        return text;
    }

    /**
     * Retrieves the system date when the comment was created.
     *
     * @return The creation date.
     */
    public LocalDate getCreatedAt() {
        return createdAt;
    }

    /**
     * Retrieves the Ethics Committee Member who authored the comment.
     *
     * @return The author of the comment.
     */
    public EthicsCommitteeMember getAuthor() {
        return author;
    }

    /**
     * Retrieves the specific section targeted by this comment.
     *
     * @return The targeted section, or null if an item is targeted instead.
     */
    public Section getTargetSection() {
        return targetSection;
    }

    /**
     * Retrieves the specific item targeted by this comment.
     *
     * @return The targeted item, or null if a section is targeted instead.
     */
    public Item getTargetItem() {
        return targetItem;
    }

    /**
     * Returns a formatted textual representation of the comment, including the timestamp,
     * the author's name, the target (Section or Item), and the comment text.
     *
     * @return A formatted string displaying the comment information.
     */
    @Override
    public String toString() {
        String target = (targetSection != null)
                ? "Section [" + targetSection.getClass().getSimpleName() + "]"
                : "Item [" + targetItem.getClass().getSimpleName() + "]";
        return "[" + createdAt + "] " + author.getName() + " -> " + target + ": " + text;
    }
}