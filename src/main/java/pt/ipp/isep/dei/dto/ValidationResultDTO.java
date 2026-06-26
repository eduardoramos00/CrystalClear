package pt.ipp.isep.dei.dto;

import pt.ipp.isep.dei.domain.enums.DeclarationStatus;

/**
 * Transfers the validation result from the service back to the UI.
 */
public class ValidationResultDTO {

    private DeclarationStatus status;
    private String message;
    private int numberOfComments;

    /**
     * Constructs a validation result DTO.
     *
     * @param status validation status
     * @param message validation message
     * @param numberOfComments number of comments added
     */
    public ValidationResultDTO(DeclarationStatus status, String message, int numberOfComments) {
        this.status           = status;
        this.message          = message;
        this.numberOfComments = numberOfComments;
    }

    /**
     * Gets the validation status.
     *
     * @return validation status
     */
    public DeclarationStatus getStatus()  { return status; }

    /**
     * Gets the validation message.
     *
     * @return validation message
     */
    public String getMessage()            { return message; }

    /**
     * Gets the number of comments.
     *
     * @return number of comments
     */
    public int getNumberOfComments()      { return numberOfComments; }

    /**
     * Returns a textual representation of the validation result.
     *
     * @return validation result information
     */
    @Override
    public String toString() {
        return "Result: " + status + " | " + message
                + (numberOfComments > 0 ? " | Comments: " + numberOfComments : "");
    }
}