package de.uniwue.dachs.haeuserbuch_backend.controller;

import de.uniwue.dachs.haeuserbuch_backend.DTO.CitizenshipDTO;
import de.uniwue.dachs.haeuserbuch_backend.DTO.CitizenshipOverviewDTO;
import de.uniwue.dachs.haeuserbuch_backend.DTO.FullTextSearch.CitizenshipFullTextSearchResult;
import de.uniwue.dachs.haeuserbuch_backend.DTO.GeoJsonDTO.FeatureCollection;
import de.uniwue.dachs.haeuserbuch_backend.DTO.Migration.MigrationPlaceDTO;
import de.uniwue.dachs.haeuserbuch_backend.DTO.PreviewDTO.CitizenshipPreviewDTO;
import de.uniwue.dachs.haeuserbuch_backend.service.CitizenshipService;
import de.uniwue.dachs.haeuserbuch_backend.search.SearchMatching;
import de.uniwue.dachs.haeuserbuch_backend.specification.CitizenshipSearchCriteria;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/citizenships")
public class CitizenshipController {
    private final CitizenshipService citizenshipService;

    public CitizenshipController(CitizenshipService citizenshipService) {
        this.citizenshipService = citizenshipService;
    }

    /**
     * Unfiltered list of all citizenships as full {@link CitizenshipDTO} objects.
     */
    @GetMapping("/all")
    public ResponseEntity<List<CitizenshipDTO>> getAllCitizenships() {
        return ResponseEntity.ok(citizenshipService.getAllCitizenships());
    }

    /**
     * Default view of the citizenship search: a paginated list of {@link CitizenshipOverviewDTO} objects
     * (naturalized person as full DTO). Handles requests without a {@code view} parameter or with
     * {@code view=paginated}. All filters are optional.
     */
    @GetMapping
    public ResponseEntity<Page<CitizenshipOverviewDTO>> getPaginatedCitizenships(
            @PageableDefault(sort = "id", direction = Sort.Direction.ASC)
            Pageable pageable,
            @RequestParam(required = false, value = "ref-number") String refNumber,
            @RequestParam(required = false) String signature,
            @RequestParam(required = false, value = "naturalized-person") String naturalizedPerson,
            @RequestParam(required = false, value = "naturalized-person-id") Long naturalizedPersonId,
            @RequestParam(required = false, value = "naturalized-person-job") String naturalizedPersonJob,
            @RequestParam(required = false, value = "naturalized-person-origin") String naturalizedPersonOrigin,
            @RequestParam(required = false) String guarantor,
            @RequestParam(required = false, value = "guarantor-id") Long guarantorId,
            @RequestParam(required = false, value = "guarantor-job") String guarantorJob,
            @RequestParam(required = false, value = "guarantor-origin") String guarantorOrigin,
            @RequestParam(required = false, value = "year-naturalization") Integer yearNaturalization,
            @RequestParam(required = false, value = "year-from") Integer yearFrom,
            @RequestParam(required = false, value = "year-to") Integer yearTo,
            @RequestParam(required = false, value = "primary-source") String primarySource,
            @RequestParam(required = false, value = "secondary-source") String secondarySource
    ) {
        CitizenshipSearchCriteria criteria = new CitizenshipSearchCriteria(
                refNumber, signature,
                naturalizedPerson, naturalizedPersonId, naturalizedPersonJob, naturalizedPersonOrigin,
                guarantor, guarantorId, guarantorJob, guarantorOrigin,
                yearNaturalization, yearFrom, yearTo, primarySource, secondarySource
        );
        return ResponseEntity.ok(citizenshipService.searchPaginated(criteria, pageable));
    }

    /**
     * Flat view of the citizenship search ({@code view=flat}): an unpaginated list of lightweight
     * {@link CitizenshipPreviewDTO} objects. At least one filter is required; use {@code /all} for an unfiltered list.
     */
    @GetMapping(params = "view=flat")
    public ResponseEntity<List<CitizenshipPreviewDTO>> getFlatCitizenships(
            Sort sort,
            @RequestParam(required = false, value = "ref-number") String refNumber,
            @RequestParam(required = false) String signature,
            @RequestParam(required = false, value = "naturalized-person") String naturalizedPerson,
            @RequestParam(required = false, value = "naturalized-person-id") Long naturalizedPersonId,
            @RequestParam(required = false, value = "naturalized-person-job") String naturalizedPersonJob,
            @RequestParam(required = false, value = "naturalized-person-origin") String naturalizedPersonOrigin,
            @RequestParam(required = false) String guarantor,
            @RequestParam(required = false, value = "guarantor-id") Long guarantorId,
            @RequestParam(required = false, value = "guarantor-job") String guarantorJob,
            @RequestParam(required = false, value = "guarantor-origin") String guarantorOrigin,
            @RequestParam(required = false, value = "year-naturalization") Integer yearNaturalization,
            @RequestParam(required = false, value = "year-from") Integer yearFrom,
            @RequestParam(required = false, value = "year-to") Integer yearTo,
            @RequestParam(required = false, value = "primary-source") String primarySource,
            @RequestParam(required = false, value = "secondary-source") String secondarySource
    ) {
        CitizenshipSearchCriteria criteria = new CitizenshipSearchCriteria(
                refNumber, signature,
                naturalizedPerson, naturalizedPersonId, naturalizedPersonJob, naturalizedPersonOrigin,
                guarantor, guarantorId, guarantorJob, guarantorOrigin,
                yearNaturalization, yearFrom, yearTo, primarySource, secondarySource
        );
        if (criteria.isEmpty()) return ResponseEntity.badRequest().build();
        return ResponseEntity.ok(citizenshipService.searchFlat(criteria, sort));
    }

    /**
     * Immigration ({@code type=immigration}): identified origin places of the naturalized persons matching the
     * filters, each with the number of persons. All filters are optional.
     * <ul>
     *     <li>{@code view=geojson}: {@link FeatureCollection} of places with coordinates</li>
     *     <li>{@code view=flat}: list of {@link MigrationPlaceDTO} objects, also places without coordinates</li>
     * </ul>
     */
    @GetMapping(value = "/migration", params = "type=immigration")
    public ResponseEntity<?> getImmigrationPlaces(
            @RequestParam String view,
            @RequestParam(required = false, value = "ref-number") String refNumber,
            @RequestParam(required = false) String signature,
            @RequestParam(required = false, value = "naturalized-person") String naturalizedPerson,
            @RequestParam(required = false, value = "naturalized-person-id") Long naturalizedPersonId,
            @RequestParam(required = false, value = "naturalized-person-job") String naturalizedPersonJob,
            @RequestParam(required = false, value = "naturalized-person-origin") String naturalizedPersonOrigin,
            @RequestParam(required = false) String guarantor,
            @RequestParam(required = false, value = "guarantor-id") Long guarantorId,
            @RequestParam(required = false, value = "guarantor-job") String guarantorJob,
            @RequestParam(required = false, value = "guarantor-origin") String guarantorOrigin,
            @RequestParam(required = false, value = "year-naturalization") Integer yearNaturalization,
            @RequestParam(required = false, value = "year-from") Integer yearFrom,
            @RequestParam(required = false, value = "year-to") Integer yearTo,
            @RequestParam(required = false, value = "primary-source") String primarySource,
            @RequestParam(required = false, value = "secondary-source") String secondarySource
    ) {
        CitizenshipSearchCriteria criteria = new CitizenshipSearchCriteria(
                refNumber, signature,
                naturalizedPerson, naturalizedPersonId, naturalizedPersonJob, naturalizedPersonOrigin,
                guarantor, guarantorId, guarantorJob, guarantorOrigin,
                yearNaturalization, yearFrom, yearTo, primarySource, secondarySource
        );
        return switch (view) {
            case "geojson" -> ResponseEntity.ok(citizenshipService.getImmigrationFeatures(criteria));
            case "flat" -> ResponseEntity.ok(citizenshipService.getImmigrationPlaces(criteria));
            default -> ResponseEntity.badRequest().build();
        };
    }

    /**
     * Emigration ({@code type=emigration}): emigration places of the naturalized persons matching the filters,
     * each with the number of persons. All filters are optional.
     * <ul>
     *     <li>{@code view=geojson}: {@link FeatureCollection} of places with coordinates</li>
     *     <li>{@code view=flat}: list of {@link MigrationPlaceDTO} objects, also places without coordinates</li>
     * </ul>
     */
    @GetMapping(value = "/migration", params = "type=emigration")
    public ResponseEntity<?> getEmigrationPlaces(
            @RequestParam String view,
            @RequestParam(required = false, value = "ref-number") String refNumber,
            @RequestParam(required = false) String signature,
            @RequestParam(required = false, value = "naturalized-person") String naturalizedPerson,
            @RequestParam(required = false, value = "naturalized-person-id") Long naturalizedPersonId,
            @RequestParam(required = false, value = "naturalized-person-job") String naturalizedPersonJob,
            @RequestParam(required = false, value = "naturalized-person-origin") String naturalizedPersonOrigin,
            @RequestParam(required = false) String guarantor,
            @RequestParam(required = false, value = "guarantor-id") Long guarantorId,
            @RequestParam(required = false, value = "guarantor-job") String guarantorJob,
            @RequestParam(required = false, value = "guarantor-origin") String guarantorOrigin,
            @RequestParam(required = false, value = "year-naturalization") Integer yearNaturalization,
            @RequestParam(required = false, value = "year-from") Integer yearFrom,
            @RequestParam(required = false, value = "year-to") Integer yearTo,
            @RequestParam(required = false, value = "primary-source") String primarySource,
            @RequestParam(required = false, value = "secondary-source") String secondarySource
    ) {
        CitizenshipSearchCriteria criteria = new CitizenshipSearchCriteria(
                refNumber, signature,
                naturalizedPerson, naturalizedPersonId, naturalizedPersonJob, naturalizedPersonOrigin,
                guarantor, guarantorId, guarantorJob, guarantorOrigin,
                yearNaturalization, yearFrom, yearTo, primarySource, secondarySource
        );
        return switch (view) {
            case "geojson" -> ResponseEntity.ok(citizenshipService.getEmigrationFeatures(criteria));
            case "flat" -> ResponseEntity.ok(citizenshipService.getEmigrationPlaces(criteria));
            default -> ResponseEntity.badRequest().build();
        };
    }

    /**
     * Single citizenship as full {@link CitizenshipDTO}; {@code 404} if it does not exist.
     */
    @GetMapping("/{id}")
    public ResponseEntity<CitizenshipDTO> getCitizenshipById(@PathVariable Long id) {
        return citizenshipService.getCitizenshipById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.status(404).build());
    }

    /**
     * Creates a citizenship; returns the created {@link CitizenshipDTO} with {@code 201}.
     */
    @PostMapping
    public ResponseEntity<CitizenshipDTO> createCitizenship(@RequestBody CitizenshipDTO citizenshipDTO) {
        CitizenshipDTO createdCitizenship = citizenshipService.createCitizenship(citizenshipDTO);
        return ResponseEntity.status(201).body(createdCitizenship);
    }

    /**
     * Updates an existing citizenship; {@code 404} if it does not exist.
     */
    @PutMapping("/{id}")
    public ResponseEntity<CitizenshipDTO> updateCitizenship(@PathVariable Long id, @RequestBody CitizenshipDTO citizenshipDTO) {
        try {
            CitizenshipDTO citizenship = citizenshipService.updateCitizenship(id, citizenshipDTO);
            return ResponseEntity.ok(citizenship);
        } catch (Exception e) {
            return ResponseEntity.status(404).build();
        }
    }

    /**
     * Deletes a citizenship; {@code 204} on success, {@code 404} if it does not exist.
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteCitizenship(@PathVariable Long id) {
        try {
            citizenshipService.deleteCitizenship(id);
            return ResponseEntity.status(204).build();
        } catch (Exception e) {
            return ResponseEntity.status(404).build();
        }
    }

    /**
     * Paginated full-text search over citizenship texts (linguistic by default, literal with {@code exact=true}).
     */
    @GetMapping("/fulltextsearch")
    public ResponseEntity<Page<CitizenshipFullTextSearchResult>> searchCitizenshipFulltext(
            @RequestParam String query,
            @RequestParam(required = false) Boolean fuzzy,
            @RequestParam(defaultValue = "false") boolean exact,
            @PageableDefault(sort = "id", direction = Sort.Direction.ASC)
            Pageable pageable
    ) {
        Page<CitizenshipFullTextSearchResult> results = citizenshipService.searchCitizenshipFullText(query, SearchMatching.resolveFuzzy(fuzzy, exact), pageable);
        return ResponseEntity.ok(results);
    }
}
