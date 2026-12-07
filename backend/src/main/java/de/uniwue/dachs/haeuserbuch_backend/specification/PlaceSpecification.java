package de.uniwue.dachs.haeuserbuch_backend.specification;

import de.uniwue.dachs.haeuserbuch_backend.model.Place;
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.JoinType;
import org.springframework.data.jpa.domain.Specification;

public class PlaceSpecification {
    /** Matches the real name as well as the alternative names */
    public static Specification<Place> hasName(String name) {
        return (root, query, criteriaBuilder) -> {
            assert query != null;
            query.distinct(true);
            Join<Place, String> altNamesJoin = root.join("altNames", JoinType.LEFT);
            String pattern = "%" + name.strip().toLowerCase() + "%";
            return criteriaBuilder.or(
                    criteriaBuilder.like(criteriaBuilder.lower(root.get("realName")), pattern),
                    criteriaBuilder.like(criteriaBuilder.lower(altNamesJoin), pattern)
            );
        };
    }

    /** {@code true}: place has coordinates, {@code false}: place has no coordinates */
    public static Specification<Place> hasGeodata(boolean hasGeodata) {
        return (root, query, criteriaBuilder) -> hasGeodata
                ? criteriaBuilder.isNotNull(root.get("coordinates"))
                : criteriaBuilder.isNull(root.get("coordinates"));
    }
}
