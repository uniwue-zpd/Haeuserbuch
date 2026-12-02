package de.uniwue.dachs.haeuserbuch_backend.DTO.GeoJsonDTO;

import lombok.Getter;
import lombok.Setter;

/**
 * GeoJSON properties of a migration place: its id, name and the number of naturalized persons linked to it
 */
@Getter
@Setter
public class MigrationPlaceProperties extends Properties {
    private Long id;
    private String realName;
    private Long count;
}
