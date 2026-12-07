/**
 * Represents a place with all attributes except its geometry (paginated view).
 * Use the GeoJSON view ({@link Feature} with {@link PlaceProperties}) for coordinates.
 */
export interface PlaceDTO extends Auditable {
    realName: string | null;
    altNames: string[] | [];
}

/**
 * Represents a preview DTO of a place, e.g. as origin or emigration place of a person (flat view).
 */
export interface PlacePreviewDTO {
    id: number;
    realName: string | null;
    altNames: string[] | [];
}

/**
 * Filters for the place views. All filters are optional.
 * `name` matches the real name or one of the alternative names;
 * `has-geodata`: `true` only georeferenced places, `false` only places without coordinates, omitted all places.
 */
export interface FilterPlace extends Pageable {
    name?: string;
    "has-geodata"?: boolean;
}
