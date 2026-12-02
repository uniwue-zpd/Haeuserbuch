package de.uniwue.dachs.haeuserbuch_backend.DTO.Migration;

/**
 * Place of a migration (origin or emigration place of naturalized persons) with the number of persons linked to it
 */
public record MigrationPlaceDTO(
        Long id,
        String realName,
        Long count
) {}
