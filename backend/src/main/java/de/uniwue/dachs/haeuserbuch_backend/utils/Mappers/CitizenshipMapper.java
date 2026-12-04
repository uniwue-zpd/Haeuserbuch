package de.uniwue.dachs.haeuserbuch_backend.utils.Mappers;

import de.uniwue.dachs.haeuserbuch_backend.DTO.CitizenshipDTO;
import de.uniwue.dachs.haeuserbuch_backend.DTO.CitizenshipOverviewDTO;
import de.uniwue.dachs.haeuserbuch_backend.DTO.PreviewDTO.CitizenshipPreviewDTO;
import de.uniwue.dachs.haeuserbuch_backend.DTO.Register.CitizenshipPersonRow;
import de.uniwue.dachs.haeuserbuch_backend.model.Citizenship;
import org.springframework.stereotype.Component;

@Component
public class CitizenshipMapper {
    private final PersonMapper personMapper;
    private final SourceMapper sourceMapper;

    public CitizenshipMapper(PersonMapper personMapper, SourceMapper sourceMapper) {
        this.personMapper = personMapper;
        this.sourceMapper = sourceMapper;
    }

    public Citizenship DTOToCitizenship(CitizenshipDTO citizenshipDTO) {
        Citizenship citizenship = new Citizenship();
        citizenship.setSignature(citizenshipDTO.getSignature());
        citizenship.setPerson(personMapper.PreviewDTOToPerson(citizenshipDTO.getPerson()));
        citizenship.setMentionedPersons(personMapper.PreviewDTOsToPersons(citizenshipDTO.getMentionedPersons()));
        citizenship.setGuarantors(personMapper.PreviewDTOsToPersons(citizenshipDTO.getGuarantors()));
        citizenship.setPrimarySource(sourceMapper.SourceDTOToSource(citizenshipDTO.getPrimarySource()));
        citizenship.setSecondarySource(sourceMapper.SourceDTOToSource(citizenshipDTO.getSecondarySource()));
        citizenship.setRefNumber(citizenshipDTO.getRefNumber());
        citizenship.setDateNaturalization(citizenshipDTO.getDateNaturalization());
        citizenship.setDateMisc(citizenshipDTO.getDateMisc());
        citizenship.setEntryText(citizenshipDTO.getEntryText());
        citizenship.setAddendum(citizenshipDTO.getAddendum());
        citizenship.setInternalNotes(citizenshipDTO.getInternalNotes());
        citizenship.setGeneralNotes(citizenshipDTO.getGeneralNotes());
        return citizenship;
    }

    public CitizenshipDTO CitizenshipToDTO(Citizenship citizenship) {
        CitizenshipDTO citizenshipDTO = new CitizenshipDTO();
        citizenshipDTO.setId(citizenship.getId());
        citizenshipDTO.setSignature(citizenship.getSignature());
        citizenshipDTO.setPerson(personMapper.PersonToPreviewDTO(citizenship.getPerson()));
        citizenshipDTO.setMentionedPersons(personMapper.PersonsToPreviewDTOs(citizenship.getMentionedPersons()));
        citizenshipDTO.setGuarantors(personMapper.PersonsToPreviewDTOs(citizenship.getGuarantors()));
        citizenshipDTO.setPrimarySource(sourceMapper.SourceToDTO(citizenship.getPrimarySource()));
        citizenshipDTO.setSecondarySource(sourceMapper.SourceToDTO(citizenship.getSecondarySource()));
        citizenshipDTO.setRefNumber(citizenship.getRefNumber());
        citizenshipDTO.setDateNaturalization(citizenship.getDateNaturalization());
        citizenshipDTO.setYearNaturalization(citizenship.getYearNaturalization());
        citizenshipDTO.setDateMisc(citizenship.getDateMisc());
        citizenshipDTO.setEntryText(citizenship.getEntryText());
        citizenshipDTO.setAddendum(citizenship.getAddendum());
        citizenshipDTO.setInternalNotes(citizenship.getInternalNotes());
        citizenshipDTO.setGeneralNotes(citizenship.getGeneralNotes());
        citizenshipDTO.setCreatedBy(citizenship.getCreatedBy());
        citizenshipDTO.setCreatedDate(citizenship.getCreatedDate());
        citizenshipDTO.setLastModifiedBy(citizenship.getLastModifiedBy());
        citizenshipDTO.setLastModifiedDate(citizenship.getLastModifiedDate());
        return citizenshipDTO;
    }

    /** Overview projection for the paged list: the naturalized person is mapped as a full {@link de.uniwue.dachs.haeuserbuch_backend.DTO.PersonDTO}. */
    public CitizenshipOverviewDTO CitizenshipToOverviewDTO(Citizenship citizenship) {
        CitizenshipOverviewDTO overviewDTO = new CitizenshipOverviewDTO();
        overviewDTO.setId(citizenship.getId());
        overviewDTO.setSignature(citizenship.getSignature());
        overviewDTO.setPerson(citizenship.getPerson() == null ? null : personMapper.PersonToDTO(citizenship.getPerson()));
        overviewDTO.setMentionedPersons(personMapper.PersonsToPreviewDTOs(citizenship.getMentionedPersons()));
        overviewDTO.setGuarantors(personMapper.PersonsToPreviewDTOs(citizenship.getGuarantors()));
        overviewDTO.setPrimarySource(sourceMapper.SourceToDTO(citizenship.getPrimarySource()));
        overviewDTO.setSecondarySource(sourceMapper.SourceToDTO(citizenship.getSecondarySource()));
        overviewDTO.setRefNumber(citizenship.getRefNumber());
        overviewDTO.setDateNaturalization(citizenship.getDateNaturalization());
        overviewDTO.setYearNaturalization(citizenship.getYearNaturalization());
        overviewDTO.setDateMisc(citizenship.getDateMisc());
        overviewDTO.setEntryText(citizenship.getEntryText());
        overviewDTO.setAddendum(citizenship.getAddendum());
        overviewDTO.setInternalNotes(citizenship.getInternalNotes());
        overviewDTO.setGeneralNotes(citizenship.getGeneralNotes());
        overviewDTO.setCreatedBy(citizenship.getCreatedBy());
        overviewDTO.setCreatedDate(citizenship.getCreatedDate());
        overviewDTO.setLastModifiedBy(citizenship.getLastModifiedBy());
        overviewDTO.setLastModifiedDate(citizenship.getLastModifiedDate());
        return overviewDTO;
    }

    public CitizenshipPreviewDTO CitizenshipToPreviewDTO(Citizenship citizenship) {
        if (citizenship == null) return null;
        CitizenshipPreviewDTO citizenshipPreviewDTO = new CitizenshipPreviewDTO();
        citizenshipPreviewDTO.setId(citizenship.getId());
        citizenshipPreviewDTO.setSignature(citizenship.getSignature());
        citizenshipPreviewDTO.setRefNumber(citizenship.getRefNumber());
        citizenshipPreviewDTO.setYearNaturalization(citizenship.getYearNaturalization());
        return citizenshipPreviewDTO;
    }

    public CitizenshipPreviewDTO CitizenshipPersonRowToPreviewDTO(CitizenshipPersonRow row) {
        if (row == null) return null;
        CitizenshipPreviewDTO citizenshipPreviewDTO = new CitizenshipPreviewDTO();
        citizenshipPreviewDTO.setId(row.citizenshipId());
        citizenshipPreviewDTO.setSignature(row.signature());
        citizenshipPreviewDTO.setRefNumber(row.refNumber());
        return citizenshipPreviewDTO;
    }
}
