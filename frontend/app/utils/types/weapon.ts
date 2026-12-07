/**
 * Represents a weapon (weapon category, e.g. "Hellebarde") with all attributes.
 * Used for create, update, single-entry reads and the paged overview.
 */
export interface WeaponDTO extends Auditable {
    name: string | null;
    altNames: string[] | [];
    description: string | null;
}

/**
 * Represents a preview DTO of a weapon, e.g. as the normalized weapon category of a person's weaponry
 */
export interface WeaponPreviewDTO {
    id: number;
    name: string | null;
    description: string | null;
}

/**
 * Represents an object describing available weapon filtering options
 */
export interface FilterWeapon extends Pageable {
    /** Matches the name as well as the alternative names */
    name?: string;
    description?: string;
}
