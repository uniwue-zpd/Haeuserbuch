package de.uniwue.dachs.haeuserbuch_backend.DTO;

import de.uniwue.dachs.haeuserbuch_backend.model.BaseEntity;
import de.uniwue.dachs.haeuserbuch_backend.model.Job;
import lombok.Getter;
import lombok.Setter;

import java.util.Set;

/**
 * Data Transfer Object representing a {@link Job} (occupation category) with all attributes;
 * used for create, update, single-entry reads and the paginated overview.
 */
@Getter
@Setter
public class JobDTO extends BaseEntity {
    private String name;
    private Set<String> altNames;
    private String description;
}
