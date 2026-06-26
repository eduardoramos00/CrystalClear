package pt.ipp.isep.dei.controller;

import pt.ipp.isep.dei.domain.declaration.DeclarationOfInterests;
import pt.ipp.isep.dei.domain.enums.DeclarationStatus;
import pt.ipp.isep.dei.repository.DeclarationOfInterestsRepository;
import pt.ipp.isep.dei.service.ExportDeclarationDatasetService;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;

/**
 * Controller for US24 — Export Declaration Dataset (Table 2) to CSV.
 */
public class ExportDeclarationDatasetController {

    private final DeclarationOfInterestsRepository declarationRepository;
    private final ExportDeclarationDatasetService service;

    /**
     * Creates the controller bound to its collaborators.
     *
     * @param declarationRepository repository of declarations
     * @param service               service producing the Table 2 CSV
     */
    public ExportDeclarationDatasetController(DeclarationOfInterestsRepository declarationRepository,
                                              ExportDeclarationDatasetService service) {
        if (declarationRepository == null) {
            throw new IllegalArgumentException("Declaration repository cannot be null.");
        }
        if (service == null) {
            throw new IllegalArgumentException("Service cannot be null.");
        }
        this.declarationRepository = declarationRepository;
        this.service = service;
    }

    /**
     * Exports the Declaration Dataset CSV to {@code target}.
     *
     * @param target file to write
     * @return number of rows exported (excluding header)
     * @throws IOException if any I/O error occurs
     */
    public int export(Path target) throws IOException {
        List<DeclarationOfInterests> all = declarationRepository.findAll();
        service.exportToFile(target, all);
        int rows = 0;
        for (DeclarationOfInterests d : all) {
            if (d != null && d.getStatus() == DeclarationStatus.VALIDATED) rows++;
        }
        return rows;
    }
}
