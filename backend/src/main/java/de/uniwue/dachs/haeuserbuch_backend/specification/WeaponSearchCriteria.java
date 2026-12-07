package de.uniwue.dachs.haeuserbuch_backend.specification;

import java.util.stream.Stream;

/**
 * Bundles all optional search and filter criteria for weapons (weapon categories).
 * Each non-blank value is applied as an AND-condition.
 *
 * @param name matches the name or one of the alternative names
 * @param description matches the description
 */
public record WeaponSearchCriteria(
        String name,
        String description
) {
    /**
     * @return {@code true} if no criterion is set
     */
    public boolean isEmpty() {
        return Stream.of(name, description).allMatch(v -> v == null || v.isBlank());
    }
}
