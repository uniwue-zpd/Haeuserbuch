package de.uniwue.dachs.haeuserbuch_backend.DTO;

import de.uniwue.dachs.haeuserbuch_backend.DTO.PreviewDTO.PersonPreviewDTO;
import de.uniwue.dachs.haeuserbuch_backend.model.BaseEntity;
import lombok.Getter;
import lombok.Setter;

import java.util.Set;

/**
 * Data Transfer Object representing a citizenship record associated with a person.
 * All persons are referenced as {@link PersonPreviewDTO}s; used for create, update and single-entry reads.
 */
@Getter
@Setter
public class CitizenshipDTO extends BaseEntity {
    private String signature;
    private String refNumber;
    private PersonPreviewDTO person;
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
