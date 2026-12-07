package de.uniwue.dachs.haeuserbuch_backend.DTO;

import de.uniwue.dachs.haeuserbuch_backend.DTO.PreviewDTO.PlacePreviewDTO;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class PersonEmigrationDTO {
    private String originalText;
    private PlacePreviewDTO place;
}
