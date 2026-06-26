package pt.ipp.isep.dei.service;

import pt.ipp.isep.dei.domain.institution.Function;
import pt.ipp.isep.dei.repository.FunctionRepository;

/**
 * US05 — Register Functions/Positions.
 *
 * <p>Functions are generic across institutions (AC1) — they are not bound to a
 * specific institution. The Domain Model shows the relation lives on the item:
 * {@code ProfessionalPositionItem "0..*" --> "1..*" Function : performs >}.
 *
 * <p>AC2 (functions selectable from a predefined list when used in a
 * Professional Position) is satisfied by simply persisting them in the
 * {@link FunctionRepository}; US06 (Submit Declaration) already reads from
 * {@link FunctionRepository#findAll()} for selection.
 */
public class RegisterFunctionService {

    private final FunctionRepository functionRepository;

    /**
     * Creates the service.
     *
     * @param functionRepository repository where the new function will be stored (not null)
     */
    public RegisterFunctionService(FunctionRepository functionRepository) {
        if (functionRepository == null) {
            throw new IllegalArgumentException("Function repository cannot be null.");
        }
        this.functionRepository = functionRepository;
    }

    /**
     * Registers a new function.
     *
     * @param name function name
     * @return the registered function
     * @throws IllegalArgumentException when the name is blank
     * @throws IllegalStateException when a function with the same name already exists
     */
    public Function register(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Function name is required.");
        }
        String normalised = name.trim();
        if (functionRepository.existsByName(normalised)) {
            throw new IllegalStateException("A function named '" + normalised + "' is already registered.");
        }
        Function created = new Function(normalised);
        functionRepository.save(created);
        return created;
    }
}
