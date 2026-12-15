package de.uniwue.dachs.haeuserbuch_backend.service;

import de.uniwue.dachs.haeuserbuch_backend.DTO.PreviewDTO.CitizenshipPreviewDTO;
import de.uniwue.dachs.haeuserbuch_backend.DTO.PreviewDTO.PersonPreviewDTO;
import de.uniwue.dachs.haeuserbuch_backend.DTO.PreviewDTO.WeaponPreviewDTO;
import de.uniwue.dachs.haeuserbuch_backend.DTO.Register.RegisterDTO;
import de.uniwue.dachs.haeuserbuch_backend.DTO.Register.RegisterEntryRow;
import de.uniwue.dachs.haeuserbuch_backend.DTO.Register.RegisterRow;
import de.uniwue.dachs.haeuserbuch_backend.DTO.WeaponDTO;
import de.uniwue.dachs.haeuserbuch_backend.model.Weapon;
import de.uniwue.dachs.haeuserbuch_backend.repository.WeaponRepository;
import de.uniwue.dachs.haeuserbuch_backend.search.SearchIndexAffecting;
import de.uniwue.dachs.haeuserbuch_backend.specification.WeaponSearchCriteria;
import de.uniwue.dachs.haeuserbuch_backend.specification.WeaponSpecification;
import de.uniwue.dachs.haeuserbuch_backend.utils.Mappers.PersonMapper;
import de.uniwue.dachs.haeuserbuch_backend.utils.Mappers.WeaponMapper;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Stream;

import static de.uniwue.dachs.haeuserbuch_backend.utils.RegisterUtils.*;

@Service
public class WeaponService {
    private final WeaponRepository weaponRepository;
    private final WeaponMapper weaponMapper;
    private final PersonMapper personMapper;
    private final CitizenshipService citizenshipService;

    public WeaponService(WeaponRepository weaponRepository,
                         WeaponMapper weaponMapper,
                         PersonMapper personMapper,
                         CitizenshipService citizenshipService) {
        this.weaponRepository = weaponRepository;
        this.weaponMapper = weaponMapper;
        this.personMapper = personMapper;
        this.citizenshipService = citizenshipService;
    }

    /**
     * GET all weapons
     * @return {@link List} of all weapons as {@link WeaponDTO} objects, sorted by name
     */
    @Transactional(readOnly = true)
    public List<WeaponDTO> getAllWeapons() {
        return weaponRepository.findAll(Sort.by("name")).stream()
                .map(weaponMapper::toDTO)
                .toList();
    }

    /**
     * GET a {@link Page} of weapons matching the given criteria
     * @param criteria {@link WeaponSearchCriteria}; {@code null} values and blank strings are ignored
     * @param pageable paging params
     * @return {@link Page} of {@link WeaponDTO} objects matching the criteria
     */
    @Transactional(readOnly = true)
    public Page<WeaponDTO> searchPaginated(WeaponSearchCriteria criteria, Pageable pageable) {
        return weaponRepository.findAll(buildSpecification(criteria), pageable)
                .map(weaponMapper::toDTO);
    }

    /**
     * GET an unpaged list of weapon previews matching the given criteria
     * @param criteria {@link WeaponSearchCriteria}; {@code null} values and blank strings are ignored
     * @param sort sort order; sorted by name if unsorted
     * @return {@link List} of {@link WeaponPreviewDTO} objects
     */
    @Transactional(readOnly = true)
    public List<WeaponPreviewDTO> searchFlat(WeaponSearchCriteria criteria, Sort sort) {
        Sort effectiveSort = sort == null || sort.isUnsorted() ? Sort.by("name") : sort;
        return weaponRepository.findAll(buildSpecification(criteria), effectiveSort).stream()
                .map(weaponMapper::toPreviewDTO)
                .filter(Objects::nonNull)
                .toList();
    }

    /**
     * GET weapon by ID
     * @param id of the weapon
     * @return {@link Optional} of {@link WeaponDTO}
     */
    @Transactional(readOnly = true)
    public Optional<WeaponDTO> getWeaponById(Long id) {
        return weaponRepository.findById(id)
                .map(weaponMapper::toDTO);
    }

    /**
     * POST create a new weapon
     * @param weaponDTO {@link WeaponDTO} to be created
     * @return the created {@link WeaponDTO}
     */
    @Transactional
    @SearchIndexAffecting
    public WeaponDTO createWeapon(WeaponDTO weaponDTO) {
        return weaponMapper.toDTO(weaponRepository.save(weaponMapper.toEntity(weaponDTO)));
    }

    /**
     * PUT update an existing weapon
     * @param id of the weapon to update
     * @param weaponDTO {@link WeaponDTO} with updated data
     * @return the updated {@link WeaponDTO}
     * @throws EntityNotFoundException if the weapon with the given ID does not exist
     */
    @Transactional
    @SearchIndexAffecting
    public WeaponDTO updateWeapon(Long id, WeaponDTO weaponDTO) {
        return weaponRepository.findById(id)
                .map(existingEntity -> {
                    existingEntity.setName(weaponDTO.getName());
                    existingEntity.setAltNames(weaponDTO.getAltNames() != null ? new HashSet<>(weaponDTO.getAltNames()) : new HashSet<>());
                    existingEntity.setDescription(weaponDTO.getDescription());
                    existingEntity.setInternalNotes(weaponDTO.getInternalNotes());
                    existingEntity.setGeneralNotes(weaponDTO.getGeneralNotes());
                    return weaponMapper.toDTO(weaponRepository.save(existingEntity));
                })
                .orElseThrow(() -> new EntityNotFoundException("Weapon with ID " + id + " does not exist."));
    }

    /**
     * DELETE a weapon by its ID
     * @param id of the weapon to be deleted
     * @throws EntityNotFoundException if the weapon with the given ID does not exist
     * @throws DataIntegrityViolationException if the weapon is still assigned to persons
     */
    @Transactional
    @SearchIndexAffecting
    public void deleteWeapon(Long id) {
        if (!weaponRepository.existsById(id)) {
            throw new EntityNotFoundException("Weapon with ID " + id + " does not exist.");
        }
        weaponRepository.deleteById(id);
        weaponRepository.flush();
    }

    private Specification<Weapon> buildSpecification(WeaponSearchCriteria c) {
        Specification<Weapon> spec = Specification.where(null);
        if (c == null) return spec;
        if (hasText(c.name())) spec = spec.and(WeaponSpecification.hasName(c.name()));
        if (hasText(c.description())) spec = spec.and(WeaponSpecification.hasDescription(c.description()));
        return spec;
    }

    private static boolean hasText(String value) {
        return value != null && !value.isBlank();
    }

    /**
     * Page of weapons of at least one person, each with its persons.
     * Weapons are sorted by name and filtered by name or alternative name.
     */
    @Transactional(readOnly = true)
    public Page<RegisterDTO<PersonPreviewDTO>> getPersonRegister(String name, Pageable pageable) {
        Page<RegisterRow> weapons = weaponRepository.findPersonRegisterWeapons(normalizeName(name), unsorted(pageable));
        Map<Long, List<PersonPreviewDTO>> persons = personsByGroup(personRows(weapons), personMapper::RegisterEntryRowToPreviewDTO);
        return weapons.map(weapon -> new RegisterDTO<>(weapon.id(), weapon.name(), persons.getOrDefault(weapon.id(), List.of())));
    }

    /**
     * Page of weapons of a citizen, guarantor or mentioned person of at least one citizenship,
     * each with these citizenships. Weapons are sorted by name and filtered by name or alternative name.
     */
    @Transactional(readOnly = true)
    public Page<RegisterDTO<CitizenshipPreviewDTO>> getCitizenshipRegister(String name, Pageable pageable) {
        Page<RegisterRow> weapons = weaponRepository.findCitizenshipRegisterWeapons(normalizeName(name), unsorted(pageable));
        Map<Long, List<CitizenshipPreviewDTO>> citizenships =
                citizenshipService.getPreviewsByPersonGroups(personIdsByGroup(personRows(weapons)));
        return weapons.map(weapon -> new RegisterDTO<>(weapon.id(), weapon.name(), citizenships.getOrDefault(weapon.id(), List.of())));
    }

    /** Persons with one of the given weapons */
    private Stream<RegisterEntryRow> personRows(Page<RegisterRow> weapons) {
        List<Long> weaponIds = weapons.map(RegisterRow::id).toList();
        if (weaponIds.isEmpty()) return Stream.empty();
        return weaponRepository.findPersonEntries(weaponIds).stream();
    }
}
