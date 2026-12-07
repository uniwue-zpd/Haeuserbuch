package de.uniwue.dachs.haeuserbuch_backend.DTO;

import de.uniwue.dachs.haeuserbuch_backend.DTO.PreviewDTO.PlacePreviewDTO;
import de.uniwue.dachs.haeuserbuch_backend.model.PlaceCertainty;
import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
public class PersonOriginDTO {
    private List<PlacePreviewDTO> places = new ArrayList<>();
    private String originalText;
    private PlaceCertainty certainty;
}
