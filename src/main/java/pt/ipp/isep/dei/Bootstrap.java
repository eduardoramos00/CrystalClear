package pt.ipp.isep.dei;

import pt.ipp.isep.dei.controller.AuthenticationController;
import pt.ipp.isep.dei.domain.declaration.DeclarationOfInterests;
import pt.ipp.isep.dei.domain.declaration.item.IncomeItem;
import pt.ipp.isep.dei.domain.declaration.item.ProfessionalPositionItem;
import pt.ipp.isep.dei.domain.declaration.item.RealEstate;
import pt.ipp.isep.dei.domain.enums.*;
import pt.ipp.isep.dei.domain.institution.Function;
import pt.ipp.isep.dei.domain.institution.Institution;
import pt.ipp.isep.dei.domain.institution.Municipality;
import pt.ipp.isep.dei.domain.institution.Parish;
import pt.ipp.isep.dei.domain.mandate.Mandate;
import pt.ipp.isep.dei.domain.registration.CitizenRegistrationRequest;
import pt.ipp.isep.dei.domain.registration.JournalistRegistrationRequest;
import pt.ipp.isep.dei.domain.registration.PoliticalAgentRegistrationRequest;
import pt.ipp.isep.dei.domain.user.Citizen;
import pt.ipp.isep.dei.domain.user.EthicsCommitteeMember;
import pt.ipp.isep.dei.domain.user.PoliticalAgent;
import pt.ipp.isep.dei.domain.utils.Money;
import pt.ipp.isep.dei.repository.*;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class Bootstrap implements Runnable {

    public void run() {
        addFunctions();
        addMunicipalitiesAndParishes();
        addInstitutions();
        addUsers();
        addDemoPendingRequests();
        addDemoDeclarations();
    }

    /** Ensures all Portuguese municipalities/parishes are seeded without touching other data. */
    public void ensurePortugalLocations() {
        addMunicipalitiesAndParishes();
    }

    private void addFunctions() {
        FunctionRepository functionRepo = Repositories.getInstance().getFunctionRepository();
        functionRepo.save(new Function("Presidente da Câmara Municipal"));
        functionRepo.save(new Function("Vereador"));
        functionRepo.save(new Function("Deputado"));
        functionRepo.save(new Function("Ministro"));
        functionRepo.save(new Function("Secretário de Estado"));
    }

    private void addMunicipalitiesAndParishes() {
        MunicipalityRepository municipalityRepo = Repositories.getInstance().getMunicipalityRepository();
        ParishRepository parishRepo = Repositories.getInstance().getParishRepository();

        InputStream is = Bootstrap.class.getResourceAsStream("/portugal-locations.csv");
        if (is == null) {
            // fallback: seed just the two demo municipalities
            seedFallback(municipalityRepo, parishRepo);
            return;
        }

        try (BufferedReader reader = new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty()) continue;
                int sep = line.indexOf('|');
                String municipalityName = sep < 0 ? line : line.substring(0, sep).trim();
                if (municipalityName.isEmpty()) continue;

                // Reuse existing municipality or create new one
                Municipality m = municipalityRepo.findByName(municipalityName)
                        .orElseGet(() -> {
                            Municipality newM = new Municipality(municipalityName);
                            municipalityRepo.save(newM);
                            return newM;
                        });

                // Always add parishes that are not yet registered for this municipality
                if (sep >= 0 && sep + 1 < line.length()) {
                    String[] parishNames = line.substring(sep + 1).split(";");
                    for (String pName : parishNames) {
                        pName = pName.trim();
                        if (pName.isEmpty()) continue;
                        Parish p = new Parish(pName, m);
                        if (parishRepo.save(p)) {   // save returns false if already exists
                            m.addParish(p);
                        }
                    }
                }
            }
        } catch (Exception e) {
            System.err.println("[Bootstrap] Failed to load portugal-locations.csv: " + e.getMessage());
            seedFallback(municipalityRepo, parishRepo);
        }
    }

    private void seedFallback(MunicipalityRepository municipalityRepo, ParishRepository parishRepo) {
        Municipality porto = new Municipality("Porto");
        municipalityRepo.save(porto);
        Parish paranhos = new Parish("Paranhos", porto);
        porto.addParish(paranhos);
        parishRepo.save(paranhos);

        Municipality lisboa = new Municipality("Lisboa");
        municipalityRepo.save(lisboa);
        Parish parroquia = new Parish("Santa Maria Maior", lisboa);
        lisboa.addParish(parroquia);
        parishRepo.save(parroquia);
    }

    private void addInstitutions() {
        InstitutionRepository institutionRepository = Repositories.getInstance().getInstitutionRepository();
        MunicipalityRepository municipalityRepo = Repositories.getInstance().getMunicipalityRepository();

        Municipality porto = municipalityRepo.findByName("Porto").orElseThrow();
        Municipality lisboa = municipalityRepo.findByName("Lisboa").orElseThrow();

        Institution camaraPorto = new Institution(
                "Câmara Municipal do Porto", InstitutionType.MUNICIPALITY_COUNCIL, "500240057");
        camaraPorto.setMunicipality(porto);
        institutionRepository.save(camaraPorto);

        Institution camaraLisboa = new Institution(
                "Câmara Municipal de Lisboa", InstitutionType.MUNICIPALITY_COUNCIL, "500786772");
        camaraLisboa.setMunicipality(lisboa);
        institutionRepository.save(camaraLisboa);

        Institution juntaParanhos = new Institution(
                "Junta de Freguesia de Paranhos", InstitutionType.PARISH_COUNCIL);
        juntaParanhos.setMunicipality(porto);
        institutionRepository.save(juntaParanhos);

        // Instituição nacional — sem município
        institutionRepository.save(new Institution(
                "Assembleia da República", InstitutionType.PARLIAMENT));
    }

    private void addUsers() {
        AuthenticationRepository authRepo = Repositories.getInstance().getAuthenticationRepository();
        UserRepository userRepo = Repositories.getInstance().getUserRepository();

        authRepo.addUserRole(AuthenticationController.ROLE_ADMIN, AuthenticationController.ROLE_ADMIN);
        authRepo.addUserRole(AuthenticationController.ROLE_POLITICAL_AGENT, AuthenticationController.ROLE_POLITICAL_AGENT);
        authRepo.addUserRole(AuthenticationController.ROLE_JOURNALIST, AuthenticationController.ROLE_JOURNALIST);
        authRepo.addUserRole(AuthenticationController.ROLE_ETHICS_COMMITTEE, AuthenticationController.ROLE_ETHICS_COMMITTEE);
        authRepo.addUserRole(AuthenticationController.ROLE_CITIZEN, AuthenticationController.ROLE_CITIZEN);

        authRepo.addUserWithRole("Admin", "admin@this.app", "ADM123it", AuthenticationController.ROLE_ADMIN);
        authRepo.addUserWithRole("Joao Silva", "joao.silva@gov.pt", "JOA123sil", AuthenticationController.ROLE_POLITICAL_AGENT);
        authRepo.addUserWithRole("Pedro Jornalista", "pedro@media.pt", "PED123jor", AuthenticationController.ROLE_JOURNALIST);
        authRepo.addUserWithRole("Ana Lima", "ana@etica.pt", "ANA123eti", AuthenticationController.ROLE_ETHICS_COMMITTEE);
        authRepo.addUserWithRole("Carlos Cidadao", "carlos@cidadao.pt", "CAR123car", AuthenticationController.ROLE_CITIZEN);

        userRepo.save(new pt.ipp.isep.dei.domain.user.Administrator(
                "Admin", "admin@this.app", "ADM123it"));

        Institution assembleia = Repositories.getInstance().getInstitutionRepository()
                .findAll().stream()
                .filter(i -> "Assembleia da República".equals(i.getName()))
                .findFirst().orElseThrow();

        PoliticalAgent agente = new PoliticalAgent(
                "Joao Silva", "joao.silva@gov.pt", "JOA123sil", "123456789");
        agente.addMandate(new Mandate(
                LocalDate.of(2024, 1, 1),
                PoliticalRole.DEPUTY,
                assembleia,
                "Deputado na Assembleia"));
        userRepo.save(agente);

        userRepo.save(new pt.ipp.isep.dei.domain.user.Journalist(
                "Pedro Jornalista", "pedro@media.pt", "PED123jor", "CP-1234"));
        userRepo.save(new EthicsCommitteeMember(
                "Ana Lima", "ana@etica.pt", "ANA123eti"));
        userRepo.save(new Citizen(
                "Carlos Cidadao", "carlos@cidadao.pt", "CAR123car", "111222333"));
    }

    private void addDemoPendingRequests() {
        RegistrationRequestRepository requestRepository = Repositories.getInstance().getRegistrationRequestRepository();
        InstitutionRepository institutionRepository = Repositories.getInstance().getInstitutionRepository();

        requestRepository.save(new CitizenRegistrationRequest(
                "Maria Santos", "maria.santos@email.pt", "MAR123san", "123456789"));
        requestRepository.save(new JournalistRegistrationRequest(
                "Pedro Alves", "pedro.alves@jornal.pt", "PED123alv", "CP9876"));

        Institution camaraPorto = institutionRepository.findAll().stream()
                .filter(i -> "Câmara Municipal do Porto".equals(i.getName()))
                .findFirst().orElseThrow();
        requestRepository.save(new PoliticalAgentRegistrationRequest(
                "Ana Costa", "ana.costa@politica.pt", "ANA123cos",
                "506467473", PoliticalRole.MAYOR, camaraPorto,
                LocalDate.of(2024, 1, 1)));
    }

    /**
     * Adiciona 2 Declarações VALIDADAS para o João Silva para conseguirmos testar a US10
     * e ver as Variações Absolutas e Relativas de um ano para o outro!
     */
    private void addDemoDeclarations() {
        UserRepository userRepo = Repositories.getInstance().getUserRepository();
        InstitutionRepository institutionRepo = Repositories.getInstance().getInstitutionRepository();
        MunicipalityRepository municipalityRepo = Repositories.getInstance().getMunicipalityRepository();
        ParishRepository parishRepo = Repositories.getInstance().getParishRepository();
        FunctionRepository functionRepo = Repositories.getInstance().getFunctionRepository();
        DeclarationOfInterestsRepository declarationRepo = Repositories.getInstance().getDeclarationOfInterestsRepository();

        PoliticalAgent agent = (PoliticalAgent) userRepo.findByEmail("joao.silva@gov.pt");
        EthicsCommitteeMember validator = (EthicsCommitteeMember) userRepo.findByEmail("ana@etica.pt");

        if (agent == null || agent.getMandates().isEmpty() || validator == null) return;
        Mandate mandate = agent.getMandates().get(0);

        Institution assembleia = institutionRepo.findAll().stream()
                .filter(i -> "Assembleia da República".equals(i.getName()))
                .findFirst().orElse(null);

        Function deputado = functionRepo.findAll().stream()
                .filter(f -> "Deputado".equals(f.getName()))
                .findFirst().orElse(null);

        Municipality porto = municipalityRepo.findByName("Porto").orElseThrow();
        Parish paranhos = parishRepo.findByNameAndMunicipality("Paranhos", porto).orElseThrow();

        List<Function> functions = new ArrayList<>();
        if (deputado != null) functions.add(deputado);

        // --- DECLARAÇÃO 1: ANO 2024 ---
        DeclarationOfInterests demo1 = new DeclarationOfInterests();
        demo1.setDeclarationType(DeclarationType.INITIAL);
        demo1.setReferenceYear(2024);
        demo1.setSubmissionDate("2024-03-15");

        demo1.getProfessionalPositionSection().addItem(
                new ProfessionalPositionItem(PositionType.PUBLIC, assembleia, functions,
                        LocalDate.of(2024, 1, 1), null, new Money(48000, "EUR")));
        demo1.getIncomeSection().addItem(
                new IncomeItem(new Money(4000, "EUR"), "Vencimento base",
                        IncomeSource.OTHER, assembleia, LocalDate.of(2024, 1, 1), null));
        demo1.getAssetSection().addItem(
                new RealEstate("Apartamento T2", AssetType.URBAN, "Rua Álvaro Castelões 123",
                        porto, paranhos, new Money(180000, "EUR"), LocalDate.of(2015, 6, 1)));

        demo1.submit(agent, mandate);
        demo1.validateBy(validator);
        declarationRepo.save(demo1);

        // --- DECLARAÇÃO 2: ANO 2025 ---
        DeclarationOfInterests demo2 = new DeclarationOfInterests();
        demo2.setDeclarationType(DeclarationType.REGULAR);
        demo2.setReferenceYear(2025);
        demo2.setSubmissionDate("2025-03-15");

        demo2.getIncomeSection().addItem(
                new IncomeItem(new Money(4000, "EUR"), "Vencimento base",
                        IncomeSource.OTHER, assembleia, LocalDate.of(2024, 1, 1), null));
        demo2.getIncomeSection().addItem(
                new IncomeItem(new Money(1500, "EUR"), "Renda de garagem",
                        IncomeSource.RENTAL, null, LocalDate.of(2025, 2, 1), null));
        demo2.getAssetSection().addItem(
                new RealEstate("Apartamento T2", AssetType.URBAN, "Rua Álvaro Castelões 123",
                        porto, paranhos, new Money(180000, "EUR"), LocalDate.of(2015, 6, 1)));

        demo2.submit(agent, mandate);
        demo2.validateBy(validator);
        declarationRepo.save(demo2);
    }
}
