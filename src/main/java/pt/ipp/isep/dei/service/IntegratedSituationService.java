package pt.ipp.isep.dei.service;

import pt.ipp.isep.dei.domain.declaration.DeclarationOfInterests;
import pt.ipp.isep.dei.domain.declaration.item.AssetItem;
import pt.ipp.isep.dei.domain.declaration.item.BusinessParticipationItem;
import pt.ipp.isep.dei.domain.declaration.item.FamilyMember;
import pt.ipp.isep.dei.domain.declaration.item.IncomeItem;
import pt.ipp.isep.dei.domain.declaration.item.ProfessionalPositionItem;
import pt.ipp.isep.dei.domain.enums.DeclarationStatus;
import pt.ipp.isep.dei.domain.user.PoliticalAgent;
import pt.ipp.isep.dei.dto.IntegratedSituationDTO;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * Service that builds the Integrated Situation of a Political Agent on a
 * given reference date (US09). It applies BR04 (EXCEPTIONAL corrections
 * supersede the corrected declaration), considers only VALIDATED
 * declarations submitted on or before the reference date and filters
 * items active on that date according to BR05 (positions) and BR09 (incomes).
 */
public class IntegratedSituationService {

    /**
     * Generates the Integrated Situation snapshot for a Political Agent.
     *
     * @param agent political agent under consultation
     * @param declarations declarations to consider (the service filters out
     *                     non-validated declarations and declarations
     *                     submitted after {@code referenceDate})
     * @param referenceDate the date the snapshot refers to
     * @return populated {@link IntegratedSituationDTO}
     */
    public IntegratedSituationDTO generateSnapshot(PoliticalAgent agent,
                                                   List<DeclarationOfInterests> declarations,
                                                   LocalDate referenceDate) {
        if (agent == null) {
            throw new IllegalArgumentException("The political agent cannot be null.");
        }
        if (referenceDate == null) {
            throw new IllegalArgumentException("The reference date cannot be null.");
        }

        List<DeclarationOfInterests> eligible = filterEligible(declarations, referenceDate);
        List<DeclarationOfInterests> afterBR04 = applyBR04CorrectionLogic(eligible);

        List<ProfessionalPositionItem> positions = new ArrayList<>();
        List<IncomeItem> incomes = new ArrayList<>();
        List<AssetItem> assets = new ArrayList<>();
        List<BusinessParticipationItem> participations = new ArrayList<>();
        List<FamilyMember> householdMembers = new ArrayList<>();

        Set<ProfessionalPositionItem> seenPositions = new LinkedHashSet<>();
        Set<IncomeItem> seenIncomes = new LinkedHashSet<>();
        Set<AssetItem> seenAssets = new LinkedHashSet<>();
        Set<BusinessParticipationItem> seenParticipations = new LinkedHashSet<>();
        Set<FamilyMember> seenHousehold = new LinkedHashSet<>();

        for (DeclarationOfInterests d : afterBR04) {
            for (ProfessionalPositionItem item : d.getProfessionalPositionSection().getItems()) {
                if (isActiveOn(item.getStartDate(), item.getEndDate(), referenceDate)
                        && seenPositions.add(item)) {
                    positions.add(item);
                }
            }
            for (IncomeItem item : d.getIncomeSection().getItems()) {
                if (isActiveOn(item.getStartDate(), item.getEndDate(), referenceDate)
                        && seenIncomes.add(item)) {
                    incomes.add(item);
                }
            }
            for (AssetItem item : d.getAssetSection().getItems()) {
                LocalDate acquired = item.getAcquisitionDate();
                if (acquired != null && !acquired.isAfter(referenceDate)
                        && seenAssets.add(item)) {
                    assets.add(item);
                }
            }
            for (BusinessParticipationItem item : d.getBusinessParticipationSection().getItems()) {
                // Business participations have no own dates — they are active as long as
                // the underlying declaration is effective on the reference date (which
                // is guaranteed because the declaration survived the eligibility filter).
                if (seenParticipations.add(item)) {
                    participations.add(item);
                }
            }
            for (FamilyMember item : d.getHouseholdSection().getItems()) {
                if (seenHousehold.add(item)) {
                    householdMembers.add(item);
                }
            }
        }

        return new IntegratedSituationDTO(
                agent.getName(),
                agent.getNationalIdNumber(),
                referenceDate,
                positions,
                incomes,
                assets,
                participations,
                householdMembers,
                afterBR04.size());
    }

    /**
     * Filters the input list to keep only declarations relevant to the snapshot:
     * those VALIDATED and submitted on or before {@code referenceDate}.
     *
     * @param declarations input declarations
     * @param referenceDate snapshot date
     * @return filtered list
     */
    private List<DeclarationOfInterests> filterEligible(List<DeclarationOfInterests> declarations,
                                                        LocalDate referenceDate) {
        List<DeclarationOfInterests> result = new ArrayList<>();
        if (declarations == null) {
            return result;
        }
        for (DeclarationOfInterests d : declarations) {
            if (d == null) continue;
            if (d.getStatus() != DeclarationStatus.VALIDATED) continue;
            LocalDate submitted = d.getSubmissionDate();
            if (submitted == null || submitted.isAfter(referenceDate)) continue;
            result.add(d);
        }
        return result;
    }

    /**
     * BR04: when an EXCEPTIONAL declaration corrects another previously submitted
     * declaration, the correction supersedes the corrected one — the corrected
     * declaration must be excluded from the snapshot.
     *
     * @param declarations declarations already filtered by status and date
     * @return list with corrected (superseded) declarations removed
     */
    private List<DeclarationOfInterests> applyBR04CorrectionLogic(List<DeclarationOfInterests> declarations) {
        Set<DeclarationOfInterests> superseded = new HashSet<>();
        for (DeclarationOfInterests d : declarations) {
            DeclarationOfInterests corrected = d.getCorrectsDeclaration();
            if (corrected != null) {
                superseded.add(corrected);
            }
        }
        List<DeclarationOfInterests> result = new ArrayList<>();
        for (DeclarationOfInterests d : declarations) {
            if (!superseded.contains(d)) {
                result.add(d);
            }
        }
        return result;
    }

    /**
     * Tests whether an item with the given lifecycle dates is active on
     * {@code referenceDate}, honouring BR05/BR09 (a null end date denotes
     * an open-ended/active item).
     *
     * @param start item start date (must not be null)
     * @param end item end date (may be null)
     * @param referenceDate snapshot date
     * @return true when the item is active on the reference date
     */
    private boolean isActiveOn(LocalDate start, LocalDate end, LocalDate referenceDate) {
        if (start == null || start.isAfter(referenceDate)) {
            return false;
        }
        return end == null || !end.isBefore(referenceDate);
    }
}
