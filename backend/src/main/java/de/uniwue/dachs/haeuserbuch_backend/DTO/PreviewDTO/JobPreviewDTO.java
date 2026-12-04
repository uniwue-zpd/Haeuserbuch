package de.uniwue.dachs.haeuserbuch_backend.DTO.PreviewDTO;

import de.uniwue.dachs.haeuserbuch_backend.model.Job;
import lombok.Getter;
import lombok.Setter;

/**
 * DTO representing a {@link Job} with only the most important attributes for preview purposes.
 */
@Getter
@Setter
public class JobPreviewDTO {
    private Long id;
    private String name;
    private String description;
}
