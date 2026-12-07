package de.uniwue.dachs.haeuserbuch_backend.controller;

import de.uniwue.dachs.haeuserbuch_backend.DTO.PlaceDTO;
import de.uniwue.dachs.haeuserbuch_backend.DTO.PreviewDTO.PlacePreviewDTO;
import de.uniwue.dachs.haeuserbuch_backend.DTO.Register.RegisterDTO;
import de.uniwue.dachs.haeuserbuch_backend.service.PlaceService;
import de.uniwue.dachs.haeuserbuch_backend.specification.PlaceSearchCriteria;
import de.uniwue.dachs.haeuserbuch_backend.DTO.GeoJsonDTO.Feature;
import de.uniwue.dachs.haeuserbuch_backend.DTO.GeoJsonDTO.FeatureCollection;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;


@RestController
@RequestMapping("/places")
public class PlaceController {
    private final PlaceService placeService;

    public PlaceController(PlaceService placeService) {
        this.placeService = placeService;
    }

    /**
     * Unfiltered list of all places as full {@link PlaceDTO} objects (without geometry), sorted by real name.
     */
    @GetMapping("/all")
    public ResponseEntity<List<PlaceDTO>> getAllPlaces() {
        return ResponseEntity.ok(placeService.getAllPlaces());
    }

    /**
     * GeoJSON view ({@code view=geojson}): places as {@link FeatureCollection}, sorted by ID. All filters are optional.
     * A request without one of the views {@code geojson}, {@code paginated} or {@code flat} is rejected with {@code 400 Bad Request}.
     * @param name matches the real name or one of the alternative names
     * @param hasGeodata {@code true}: only places with coordinates, {@code false}: only places without; all places if omitted
     */
    @GetMapping(params = "view=geojson")
    public ResponseEntity<FeatureCollection> getGeoJsonPlaces(
            @RequestParam(required = false) String name,
            @RequestParam(required = false, value = "has-geodata") Boolean hasGeodata
    ) {
        return ResponseEntity.ok(placeService.searchGeoJson(new PlaceSearchCriteria(name, hasGeodata)));
    }

    /**
     * Paginated view ({@code view=paginated}): a page of {@link PlaceDTO} objects, sorted by real name by default.
     * All filters are optional.
     */
    @GetMapping(params = "view=paginated")
    public ResponseEntity<Page<PlaceDTO>> getPaginatedPlaces(
            @PageableDefault(sort = "realName", direction = Sort.Direction.ASC)
            Pageable pageable,
            @RequestParam(required = false) String name,
            @RequestParam(required = false, value = "has-geodata") Boolean hasGeodata
    ) {
        return ResponseEntity.ok(placeService.searchPaginated(new PlaceSearchCriteria(name, hasGeodata), pageable));
    }

    /**
     * Flat view ({@code view=flat}): unpaged list of {@link PlacePreviewDTO} objects (id, real name, alternative names),
     * e.g. for autocompletes. At least one filter is required, otherwise {@code 400 Bad Request}.
     */
    @GetMapping(params = "view=flat")
    public ResponseEntity<List<PlacePreviewDTO>> getFlatPlaces(
            @RequestParam(required = false) String name,
            @RequestParam(required = false, value = "has-geodata") Boolean hasGeodata,
            Sort sort
    ) {
        PlaceSearchCriteria criteria = new PlaceSearchCriteria(name, hasGeodata);
        if (criteria.isEmpty()) return ResponseEntity.badRequest().build();
        return ResponseEntity.ok(placeService.searchFlat(criteria, sort));
    }

    @GetMapping("/{id}")
    public ResponseEntity<Feature> getPlaceById(@PathVariable Long id) {
        return placeService.getPlaceById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.status(404).build());
    }

    @PostMapping
    public ResponseEntity<Feature> createPlace(@RequestBody Feature feature) {
        Feature createdPlace = placeService.createPlace(feature);
        return ResponseEntity.status(201).body(createdPlace);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Feature> updatePlace(@PathVariable Long id, @RequestBody Feature feature) {
        try {
            Feature updatedPlace = placeService.updatePlace(id, feature);
            return ResponseEntity.status(200).body(updatedPlace);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(404).build();
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletePlace(@PathVariable Long id) {
        try {
            placeService.deletePlace(id);
            return ResponseEntity.status(204).build();
        } catch (Exception e) {
            return ResponseEntity.status(404).build();
        }
    }

    /**
     * Place register: paged places with their related entries, filtered by real or alternative place name.
     * {@code type} is either "persons" (origin/emigration places of persons) or "citizenships" (citizenships whose citizen, guarantor or mentioned person has the place as origin/emigration place).
     */
    @GetMapping("/register")
    public ResponseEntity<Page<? extends RegisterDTO<?>>> getRegister(
            @RequestParam(name = "type") String type,
            @RequestParam(name = "name", required = false) String name,
            Pageable pageable
    ) {
        return switch (type) {
            case "persons" -> ResponseEntity.ok(placeService.getPersonRegister(name, pageable));
            case "citizenships" -> ResponseEntity.ok(placeService.getCitizenshipRegister(name, pageable));
            default -> ResponseEntity.badRequest().build();
        };
    }
}
