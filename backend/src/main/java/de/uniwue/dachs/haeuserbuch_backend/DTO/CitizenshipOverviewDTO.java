package de.uniwue.dachs.haeuserbuch_backend.DTO;

import de.uniwue.dachs.haeuserbuch_backend.DTO.PreviewDTO.PersonPreviewDTO;
import de.uniwue.dachs.haeuserbuch_backend.model.BaseEntity;
import lombok.Getter;
import lombok.Setter;

import java.util.Set;

/**
 * Data Transfer Object representing a citizenship record in the paged overview.
 * Unlike {@link CitizenshipDTO}, the naturalized person is a full {@link PersonDTO} (job, origin, ...),
 * while guarantors and mentioned persons stay {@link PersonPreviewDTO}s.
 */
@Getter
@Setter
public class CitizenshipOverviewDTO extends BaseEntity {
    private String signature;
    private String refNumber;
    private PersonDTO person;
    private Set<PersonPreviewDTO> mentionedPersons;
    private Set<PersonPreviewDTO> guarantors;
    private SourceDTO primarySource;
    private SourceDTO secondarySource;
    private String dateNaturalization;
    private Integer yearNaturalization;
    private String dateMisc;
    private String entryText;
    private String addendum;
}
