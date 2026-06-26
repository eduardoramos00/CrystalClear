package pt.ipp.isep.dei.dto;

import pt.ipp.isep.dei.domain.declaration.item.Item;
import pt.ipp.isep.dei.domain.declaration.section.Section;

/**
 * Transfers comment data from the UI to the service.
 * BR21: only one of targetSection / targetItem is set, the other is null.
 */
public class DeclarationCommentDTO {

    private Section targetSection;
    private Item targetItem;
    private String commentText;

    /**
     * Builds the comment DTO. Exactly one of {@code targetSection} or
     * {@code targetItem} must be supplied (BR21).
     *
     * @param targetSection section the comment refers to, or {@code null}
     * @param targetItem    item the comment refers to, or {@code null}
     * @param commentText   comment text (must not be blank)
     */
    public DeclarationCommentDTO(Section targetSection, Item targetItem, String commentText) {
        if (targetSection == null && targetItem == null)
            throw new IllegalArgumentException(
                    "The comment must have a target section or item. (BR21)");
        if (targetSection != null && targetItem != null)
            throw new IllegalArgumentException(
                    "The comment cannot have both a section and an item at the same time. (BR21)");
        if (commentText == null || commentText.isBlank())
            throw new IllegalArgumentException("The comment text cannot be blank.");
        this.targetSection = targetSection;
        this.targetItem    = targetItem;
        this.commentText   = commentText;
    }

    /**
     * @return the section the comment refers to, or {@code null} when the
     *         comment targets a specific item instead.
     */
    public Section getTargetSection() { return targetSection; }

    /**
     * @return the item the comment refers to, or {@code null} when the
     *         comment targets a whole section instead.
     */
    public Item    getTargetItem()    { return targetItem; }

    /**
     * @return comment text.
     */
    public String  getCommentText()   { return commentText; }
}