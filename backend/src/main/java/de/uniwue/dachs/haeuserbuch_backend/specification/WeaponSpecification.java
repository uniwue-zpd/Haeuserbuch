package de.uniwue.dachs.haeuserbuch_backend.specification;

import de.uniwue.dachs.haeuserbuch_backend.model.Weapon;
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.JoinType;
import org.springframework.data.jpa.domain.Specification;

public class WeaponSpecification {
    /** Matches the name as well as the alternative names */
    public static Specification<Weapon> hasName(String name) {
        return (root, query, criteriaBuilder) -> {
            assert query != null;
            query.distinct(true);
            Join<Weapon, String> altNamesJoin = root.join("altNames", JoinType.LEFT);
            String pattern = "%" + name.strip().toLowerCase() + "%";
            return criteriaBuilder.or(
                    criteriaBuilder.like(criteriaBuilder.lower(root.get("name")), pattern),
                    criteriaBuilder.like(criteriaBuilder.lower(altNamesJoin), pattern)
            );
        };
    }

    public static Specification<Weapon> hasDescription(String description) {
        return (root, query, criteriaBuilder) ->
                criteriaBuilder.like(criteriaBuilder.lower(root.get("description")), "%" + description.strip().toLowerCase() + "%");
    }
}
