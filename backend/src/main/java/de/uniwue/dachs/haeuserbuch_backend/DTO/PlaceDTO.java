package de.uniwue.dachs.haeuserbuch_backend.DTO;

import de.uniwue.dachs.haeuserbuch_backend.model.BaseEntity;
import de.uniwue.dachs.haeuserbuch_backend.model.Place;
import lombok.Getter;
import lombok.Setter;

import java.util.Set;

/**
 * Data Transfer Object representing a {@link Place} with all attributes except its geometry
 * (use the GeoJSON view for coordinates); used for the paginated place overview.
 */
@Getter
@Setter
public class PlaceDTO extends BaseEntity {
    private String realName;
    private Set<String> altNames;
}
