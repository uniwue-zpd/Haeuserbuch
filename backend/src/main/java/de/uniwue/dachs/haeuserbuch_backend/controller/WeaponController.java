package de.uniwue.dachs.haeuserbuch_backend.controller;

import de.uniwue.dachs.haeuserbuch_backend.DTO.PreviewDTO.WeaponPreviewDTO;
import de.uniwue.dachs.haeuserbuch_backend.DTO.Register.RegisterDTO;
import de.uniwue.dachs.haeuserbuch_backend.DTO.WeaponDTO;
import de.uniwue.dachs.haeuserbuch_backend.service.WeaponService;
import de.uniwue.dachs.haeuserbuch_backend.specification.WeaponSearchCriteria;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/weapons")
public class WeaponController {
    private final WeaponService weaponService;

    public WeaponController(WeaponService weaponService) {
        this.weaponService = weaponService;
    }

    /**
     * Unfiltered list of all weapons as full {@link WeaponDTO} objects, sorted by name.
     */
    @GetMapping("/all")
    public ResponseEntity<List<WeaponDTO>> getAllWeapons() {
        return ResponseEntity.ok(weaponService.getAllWeapons());
    }

    /**
     * Default view of the weapon search: a paginated list of {@link WeaponDTO} objects. Handles requests without a
     * {@code view} parameter or with {@code view=paginated}. All filters are optional; {@code name} matches the name
     * as well as the alternative names.
     */
    @GetMapping
    public ResponseEntity<Page<WeaponDTO>> getPaginatedWeapons(
            @PageableDefault(sort = "name", direction = Sort.Direction.ASC)
            Pageable pageable,
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String description
    ) {
        WeaponSearchCriteria criteria = new WeaponSearchCriteria(name, description);
        return ResponseEntity.ok(weaponService.searchPaginated(criteria, pageable));
    }

    /**
     * Flat view of the weapon search ({@code view=flat}): an unpaginated list of lightweight
     * {@link WeaponPreviewDTO} objects. At least one filter is required; use {@code /all} for an unfiltered list.
     */
    @GetMapping(params = "view=flat")
    public ResponseEntity<List<WeaponPreviewDTO>> getFlatWeapons(
            Sort sort,
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String description
    ) {
        WeaponSearchCriteria criteria = new WeaponSearchCriteria(name, description);
        if (criteria.isEmpty()) return ResponseEntity.badRequest().build();
        return ResponseEntity.ok(weaponService.searchFlat(criteria, sort));
    }

    /**
     * Single weapon as full {@link WeaponDTO}; {@code 404} if it does not exist.
     */
    @GetMapping("/{id}")
    public ResponseEntity<WeaponDTO> getWeaponById(@PathVariable Long id) {
        return weaponService.getWeaponById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.status(404).build());
    }

    /**
     * Creates a weapon; returns the created {@link WeaponDTO} with {@code 201}.
     */
    @PostMapping
    public ResponseEntity<WeaponDTO> createWeapon(@RequestBody WeaponDTO weaponDTO) {
        WeaponDTO createdWeapon = weaponService.createWeapon(weaponDTO);
        return ResponseEntity.status(201).body(createdWeapon);
    }

    /**
     * Updates an existing weapon; {@code 404} if it does not exist.
     */
    @PutMapping("/{id}")
    public ResponseEntity<WeaponDTO> updateWeapon(@PathVariable Long id, @RequestBody WeaponDTO weaponDTO) {
        try {
            return ResponseEntity.ok(weaponService.updateWeapon(id, weaponDTO));
        } catch (EntityNotFoundException e) {
            return ResponseEntity.status(404).build();
        }
    }

    /**
     * Deletes a weapon; {@code 204} on success, {@code 404} if it does not exist,
     * {@code 409} if it is still assigned to persons.
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteWeapon(@PathVariable Long id) {
        try {
            weaponService.deleteWeapon(id);
            return ResponseEntity.status(204).build();
        } catch (EntityNotFoundException e) {
            return ResponseEntity.status(404).build();
        } catch (DataIntegrityViolationException e) {
            return ResponseEntity.status(409).build();
        }
    }

    /**
     * Weapon register: paged weapons with their related entries, filtered by name or alternative name.
     * {@code type} is either "persons" (persons with the weapon) or "citizenships" (citizenships whose citizen,
     * guarantor or mentioned person has the weapon).
     */
    @GetMapping("/register")
    public ResponseEntity<Page<? extends RegisterDTO<?>>> getRegister(
            @RequestParam(name = "type") String type,
            @RequestParam(name = "name", required = false) String name,
            Pageable pageable
    ) {
        return switch (type) {
            case "persons" -> ResponseEntity.ok(weaponService.getPersonRegister(name, pageable));
            case "citizenships" -> ResponseEntity.ok(weaponService.getCitizenshipRegister(name, pageable));
            default -> ResponseEntity.badRequest().build();
        };
    }
}
