package de.uniwue.dachs.haeuserbuch_backend.DTO;

import de.uniwue.dachs.haeuserbuch_backend.DTO.PreviewDTO.JobPreviewDTO;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class PersonJobDTO {
    private String originalText;
    private JobPreviewDTO jobCategory;
}
