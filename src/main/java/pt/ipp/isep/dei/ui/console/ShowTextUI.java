package pt.ipp.isep.dei.ui.console;

import org.apache.commons.lang3.StringUtils;

/**
 * A generic console UI component used to display a specific block of text.
 * It is typically used for simple messages or 'About' sections.
 */
public class ShowTextUI implements Runnable {
    private String text;

    /**
     * Constructs a new ShowTextUI with the text to be displayed.
     *
     * @param text The text to display on the console.
     * @throws IllegalArgumentException If the provided text is null or blank.
     */
    public ShowTextUI(String text) {
        if (StringUtils.isBlank(text)) {
            throw new IllegalArgumentException("ShowTextUI does not support null or empty text.");
        }
        this.text = text;
    }

    /**
     * Executes the UI action, printing the text to the standard output.
     */
    @Override
    public void run() {
        System.out.println("\n");
        System.out.println(this.text);
        System.out.println("\n");
    }
}