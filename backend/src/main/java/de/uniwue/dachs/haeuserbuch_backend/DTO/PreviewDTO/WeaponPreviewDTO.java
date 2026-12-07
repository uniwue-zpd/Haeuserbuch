package de.uniwue.dachs.haeuserbuch_backend.DTO.PreviewDTO;

import de.uniwue.dachs.haeuserbuch_backend.model.Weapon;
import lombok.Getter;
import lombok.Setter;

/**
 * DTO representing a {@link Weapon} with only the most important attributes for preview purposes.
 */
@Getter
@Setter
public class WeaponPreviewDTO {
    private Long id;
    private String name;
    private String description;
}
