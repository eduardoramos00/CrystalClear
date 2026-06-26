package pt.ipp.isep.dei.controller;

import pt.ipp.isep.dei.domain.declaration.DeclarationOfInterests;
import pt.ipp.isep.dei.domain.enums.DeclarationStatus;
import pt.ipp.isep.dei.repository.DeclarationOfInterestsRepository;
import pt.ipp.isep.dei.service.ExportHoldingsDatasetService;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;

/**
 * Controller for US25 — Export Holdings Dataset (Table 3) to CSV.
 */
public class ExportHoldingsDatasetController {

    private final DeclarationOfInterestsRepository declarationRepository;
    private final ExportHoldingsDatasetService service;

    /**
     * Creates the controller bound to its collaborators.
     *
     * @param declarationRepository repository of declarations
     * @param service               service producing the Table 3 CSV
     */
    public ExportHoldingsDatasetController(DeclarationOfInterestsRepository declarationRepository,
                                           ExportHoldingsDatasetService service) {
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
     * Exports the Holdings Dataset CSV to {@code target}.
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
            if (d == null) continue;
            if (d.getStatus() != DeclarationStatus.VALIDATED) continue;
            if (d.getBusinessParticipationSection() != null) {
                rows += d.getBusinessParticipationSection().getItems().size();
            }
        }
        return rows;
    }
}
