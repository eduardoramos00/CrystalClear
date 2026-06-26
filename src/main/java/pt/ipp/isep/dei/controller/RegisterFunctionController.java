package pt.ipp.isep.dei.controller;

import pt.ipp.isep.dei.domain.institution.Function;
import pt.ipp.isep.dei.repository.FunctionRepository;
import pt.ipp.isep.dei.service.RegisterFunctionService;

/**
 * Controller for US05 — Register Function.
 */
public class RegisterFunctionController {

    private final RegisterFunctionService service;

    /**
     * Convenience constructor that builds the underlying service from the
     * supplied repository.
     *
     * @param functionRepository repository where the new function will be stored
     */
    public RegisterFunctionController(FunctionRepository functionRepository) {
        this.service = new RegisterFunctionService(functionRepository);
    }

    /**
     * Constructor used for testing: allows injecting a pre-built service.
     *
     * @param service the {@link RegisterFunctionService} collaborator (not null)
     */
    public RegisterFunctionController(RegisterFunctionService service) {
        if (service == null) {
            throw new IllegalArgumentException("Service cannot be null.");
        }
        this.service = service;
    }

    /**
     * Registers a new {@link Function} with the given name.
     *
     * @param name name of the function (must be unique)
     * @return the persisted {@link Function}
     */
    public Function register(String name) {
        return service.register(name);
    }
}
