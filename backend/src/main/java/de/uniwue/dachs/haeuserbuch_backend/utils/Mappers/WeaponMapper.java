package de.uniwue.dachs.haeuserbuch_backend.utils.Mappers;

import de.uniwue.dachs.haeuserbuch_backend.DTO.PreviewDTO.WeaponPreviewDTO;
import de.uniwue.dachs.haeuserbuch_backend.DTO.WeaponDTO;
import de.uniwue.dachs.haeuserbuch_backend.model.Weapon;
import de.uniwue.dachs.haeuserbuch_backend.repository.WeaponRepository;
import org.springframework.stereotype.Component;

import java.util.HashSet;

@Component
public class WeaponMapper {
    private final WeaponRepository weaponRepository;

    public WeaponMapper(WeaponRepository weaponRepository) {
        this.weaponRepository = weaponRepository;
    }

    /** New {@link Weapon} entity from the given {@link WeaponDTO} (id and audit fields are ignored) */
    public Weapon toEntity(WeaponDTO weaponDTO) {
        if (weaponDTO == null) return null;
        Weapon weapon = new Weapon();
        weapon.setName(weaponDTO.getName());
        weapon.setAltNames(weaponDTO.getAltNames() != null ? new HashSet<>(weaponDTO.getAltNames()) : new HashSet<>());
        weapon.setDescription(weaponDTO.getDescription());
        weapon.setInternalNotes(weaponDTO.getInternalNotes());
        weapon.setGeneralNotes(weaponDTO.getGeneralNotes());
        return weapon;
    }

    /** Existing {@link Weapon} referenced by the given {@link WeaponPreviewDTO}; {@code null} if it has no id or does not exist */
    public Weapon findEntity(WeaponPreviewDTO weaponPreviewDTO) {
        if (weaponPreviewDTO == null || weaponPreviewDTO.getId() == null) return null;
        return weaponRepository.findById(weaponPreviewDTO.getId()).orElse(null);
    }

    /** Full {@link WeaponDTO} including the audit fields */
    public WeaponDTO toDTO(Weapon weapon) {
        if (weapon == null) return null;
        WeaponDTO weaponDTO = new WeaponDTO();
        weaponDTO.setId(weapon.getId());
        weaponDTO.setName(weapon.getName());
        weaponDTO.setAltNames(weapon.getAltNames() != null ? new HashSet<>(weapon.getAltNames()) : new HashSet<>());
        weaponDTO.setDescription(weapon.getDescription());
        weaponDTO.setInternalNotes(weapon.getInternalNotes());
        weaponDTO.setGeneralNotes(weapon.getGeneralNotes());
        weaponDTO.setCreatedBy(weapon.getCreatedBy());
        weaponDTO.setCreatedDate(weapon.getCreatedDate());
        weaponDTO.setLastModifiedBy(weapon.getLastModifiedBy());
        weaponDTO.setLastModifiedDate(weapon.getLastModifiedDate());
        return weaponDTO;
    }

    /** Lightweight {@link WeaponPreviewDTO} (id, name, description) */
    public WeaponPreviewDTO toPreviewDTO(Weapon weapon) {
        if (weapon == null) return null;
        WeaponPreviewDTO weaponPreviewDTO = new WeaponPreviewDTO();
        weaponPreviewDTO.setId(weapon.getId());
        weaponPreviewDTO.setName(weapon.getName());
        weaponPreviewDTO.setDescription(weapon.getDescription());
        return weaponPreviewDTO;
    }
}
