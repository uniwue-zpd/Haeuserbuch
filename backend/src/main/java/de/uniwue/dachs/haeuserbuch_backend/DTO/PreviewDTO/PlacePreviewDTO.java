package de.uniwue.dachs.haeuserbuch_backend.DTO.PreviewDTO;

import de.uniwue.dachs.haeuserbuch_backend.model.Place;
import lombok.Getter;
import lombok.Setter;

import java.util.Set;

/**
 * DTO representing a {@link Place} with only the most important attributes for preview purposes,
 * e.g. as origin or emigration place of a person.
 */
@Getter
@Setter
public class PlacePreviewDTO {
    private Long id;
    private String realName;
    private Set<String> altNames;
}
