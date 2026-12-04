/**
 * Represents a job (occupation category) with all attributes.
 * Used for create, update, single-entry reads and the paged overview.
 */
export interface JobDTO extends Auditable {
    name: string | null;
    altNames: string[] | [];
    description: string | null;
}

/**
 * Represents a preview DTO of a job, e.g. as the normalized job category of a person
 */
export interface JobPreviewDTO {
    id: number;
    name: string | null;
    description: string | null;
}

/**
 * Represents an object describing available job filtering options
 */
export interface FilterJob extends Pageable {
    /** Matches the name as well as the alternative names */
    name?: string;
    description?: string;
}
