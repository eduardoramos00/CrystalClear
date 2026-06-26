package pt.ipp.isep.dei.repository;

import pt.ipp.isep.dei.domain.institution.Function;

import java.io.Serial;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * Repository for managing functions.
 */
public class FunctionRepository implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private List<Function> functionList = new ArrayList<Function>();

    /**
     * Gets all functions.
     *
     * @return list of functions
     */
    public List<Function> findAll() {
        return functionList;
    }

    /**
     * Finds a function by name (case-insensitive, trimmed).
     *
     * @param name function name
     * @return matching function, or {@code null} if none
     */
    public Function findByName(String name) {
        if (name == null || name.isBlank()) {
            return null;
        }
        String normalised = name.trim();
        for (Function f : functionList) {
            if (f.getName().equalsIgnoreCase(normalised)) {
                return f;
            }
        }
        return null;
    }

    /**
     * Tells whether a function with the given name already exists
     * (case-insensitive).
     *
     * @param name function name
     * @return {@code true} if a function with the given name is registered
     */
    public boolean existsByName(String name) {
        return findByName(name) != null;
    }

    /**
     * Saves a function.
     *
     * @param function function to save
     */
    public void save(Function function) {
        if (function == null) {
            throw new IllegalArgumentException("The function cannot be null.");
        }
        functionList.add(function);
    }
}
