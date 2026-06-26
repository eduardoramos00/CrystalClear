package pt.ipp.isep.dei.controller;

import pt.ipp.isep.dei.repository.DeclarationOfInterestsRepository;
import pt.ipp.isep.dei.service.ExportFamilyNetworkService;

import java.io.IOException;
import java.nio.file.Path;

/**
 * Controller for US37 — exports family entity and relationship CSVs.
 */
public class ExportFamilyNetworkController {

    private final ExportFamilyNetworkService service;
    private final DeclarationOfInterestsRepository declarationRepository;

    public ExportFamilyNetworkController(
            DeclarationOfInterestsRepository declarationRepository) {
        this.declarationRepository = declarationRepository;
        this.service = new ExportFamilyNetworkService();
    }

    /**
     * Runs the export and returns the row counts.
     *
     * @param entitiesPath      target path for entities CSV
     * @param relationshipsPath target path for relationships CSV
     * @return int[]{entityRows, relationshipRows}
     * @throws IOException if writing fails
     */
    public int[] export(Path entitiesPath, Path relationshipsPath) throws IOException {
        return service.export(entitiesPath, relationshipsPath,
                declarationRepository.findAll());
    }
}
