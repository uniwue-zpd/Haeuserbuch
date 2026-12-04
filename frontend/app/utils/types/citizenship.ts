/**
 * Represents a naturalization event listed in the citizen register.
 * All persons are previews; used for create, update and single-entry reads.
 */
export interface CitizenshipDTO extends Auditable {
    signature: string | null;
    person: PersonPreviewDTO | null;
    mentionedPersons: PersonPreviewDTO[] | [];
    guarantors: PersonPreviewDTO[] | [];
    primarySource: SourceDTO;
    secondarySource: SourceDTO | null;
    refNumber: string | null;
    dateNaturalization: string | null;
    yearNaturalization: number | null;
    dateMisc: string | null;
    entryText: string | null;
    addendum: string | null;
}

/**
 * Represents a citizenship entry in the paged overview, with the naturalized person as full {@link PersonDTO}
 */
export interface CitizenshipOverviewDTO extends Omit<CitizenshipDTO, "person"> {
    person: PersonDTO | null;
}

/**
 * Represents a preview DTO of a citizenship entry
 */
export interface CitizenshipPreviewDTO {
    id: number;
    signature: string | null;
    refNumber: string | null;
    /** Not set in register entries */
    yearNaturalization?: number | null;
}

/**
 *  Represents an object describing available citizenship filtering options
 */
export interface FilterCitizenship extends Pageable {
    'ref-number'?: string;
    signature?: string;
    'naturalized-person'?: string;
    'naturalized-person-id'?: number;
    'naturalized-person-job'?: string;
    'naturalized-person-origin'?: string;
    guarantor?: string;
    'guarantor-id'?: number;
    'guarantor-job'?: string;
    'guarantor-origin'?: string;
    'year-naturalization'?: number;
    'year-from'?: number;
    'year-to'?: number;
    'primary-source'?: string;
    'secondary-source'?: string;
}

/**
 * Represents a migration place (origin or emigration place of naturalized persons) with the number of persons
 */
export interface MigrationPlaceDTO {
    id: number;
    realName: string | null;
    count: number;
}

/**
 * GeoJSON `properties` of a migration place
 */
export interface MigrationPlaceProperties extends MigrationPlaceDTO {
    type: 'migration';
}

/**
 * A migration place as GeoJSON point feature
 */
export interface MigrationPlaceFeature {
    type: 'Feature';
    id: number;
    properties: MigrationPlaceProperties;
    geometry: Point;
}

/**
 * GeoJSON collection of migration places, returned by `/citizenships/migration?view=geojson`
 */
export interface MigrationFeatureCollection {
    type: 'FeatureCollection';
    features: MigrationPlaceFeature[];
}

/**
 * Represents a full-text search result for a citizenship entry
 */
export interface CitizenshipFullTextResult {
    id: number;
    signature: string | null;
    refNumber: string | null;
    queryResult: string;
}

/**
 * Represents an object describing available citizenship full-text search options
 */
export interface SearchCitizenshipFullText extends Pageable {
    query: string;
    fuzzy?: boolean;
    exact?: boolean;
}
