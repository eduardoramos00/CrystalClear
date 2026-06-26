package pt.ipp.isep.dei.ui.console.menu;

import org.apache.commons.lang3.StringUtils;

import java.util.Objects;

/**
 * Represents an executable option within a console menu.
 * Encapsulates the descriptive text shown to the user and the action (Runnable) to be executed.
 */
public class MenuItem {
    private final String description;
    private final Runnable ui;

    /**
     * Constructs a new MenuItem.
     *
     * @param description The text to display in the menu.
     * @param ui          The executable action associated with this menu option.
     * @throws IllegalArgumentException If the description is blank or the ui is null.
     */
    public MenuItem(String description, Runnable ui) {
        if (StringUtils.isBlank(description)) {
            throw new IllegalArgumentException("MenuItem description cannot be null or empty.");
        }
        if (Objects.isNull(ui)) {
            throw new IllegalArgumentException("MenuItem does not support a null UI.");
        }

        this.description = description;
        this.ui = ui;
    }

    /**
     * Executes the action associated with this menu item.
     */
    public void run() {
        this.ui.run();
    }

    /**
     * Checks if this menu item has the specified description.
     *
     * @param description The description to check against.
     * @return True if the descriptions match, false otherwise.
     */
    public boolean hasDescription(String description) {
        return this.description.equals(description);
    }

    @Override
    public String toString() {
        return this.description;
    }
}