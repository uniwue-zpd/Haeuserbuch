package de.uniwue.dachs.haeuserbuch_backend.DTO;

import de.uniwue.dachs.haeuserbuch_backend.DTO.PreviewDTO.WeaponPreviewDTO;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class WeaponryDTO {
    private Long id;
    private WeaponPreviewDTO weapon;
    private String originalText;
}
