package de.uniwue.dachs.haeuserbuch_backend.specification;

/**
 * Bundles all optional search and filter criteria for places.
 * Each set value is applied as an AND-condition.
 *
 * @param name matches the real name or one of the alternative names
 * @param hasGeodata {@code true}: only places with coordinates, {@code false}: only places without, {@code null}: all places
 */
public record PlaceSearchCriteria(
        String name,
        Boolean hasGeodata
) {
    /**
     * @return {@code true} if no criterion is set
     */
    public boolean isEmpty() {
        return (name == null || name.isBlank()) && hasGeodata == null;
    }
}
