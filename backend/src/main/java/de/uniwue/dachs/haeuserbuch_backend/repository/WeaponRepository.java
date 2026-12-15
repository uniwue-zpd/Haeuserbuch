package de.uniwue.dachs.haeuserbuch_backend.repository;

import de.uniwue.dachs.haeuserbuch_backend.DTO.Register.RegisterEntryRow;
import de.uniwue.dachs.haeuserbuch_backend.DTO.Register.RegisterRow;
import de.uniwue.dachs.haeuserbuch_backend.model.Weapon;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface WeaponRepository extends JpaRepository<Weapon, Long>, JpaSpecificationExecutor<Weapon> {
    /** Weapon {@code w} matches {@code :name} by name or alternative name */
    String NAME_FILTER = """
        WHERE (LOWER(w.name) LIKE LOWER(CONCAT('%', :name, '%'))
        OR EXISTS (SELECT 1 FROM Weapon w2 JOIN w2.altNames altName
        WHERE w2 = w AND LOWER(altName) LIKE LOWER(CONCAT('%', :name, '%'))))
    """;

    /** Weapon {@code w} belongs to the weaponry of at least one person */
    String HAS_PERSON_FILTER = """
        AND EXISTS (SELECT 1 FROM Person x JOIN x.weapons wr WHERE wr.weapon = w)
    """;

    /** Weapon {@code w} belongs to the weaponry of a citizen, guarantor or mentioned person of a citizenship */
    String HAS_CITIZENSHIP_FILTER = """
        AND (EXISTS (SELECT 1 FROM Citizenship c JOIN c.person x JOIN x.weapons wr WHERE wr.weapon = w)
        OR EXISTS (SELECT 1 FROM Citizenship c JOIN c.guarantors x JOIN x.weapons wr WHERE wr.weapon = w)
        OR EXISTS (SELECT 1 FROM Citizenship c JOIN c.mentionedPersons x JOIN x.weapons wr WHERE wr.weapon = w))
    """;

    String REGISTER_SELECT = """
        SELECT new de.uniwue.dachs.haeuserbuch_backend.DTO.Register.RegisterRow(w.id, w.name)
        FROM Weapon w
    """;

    String REGISTER_ORDER = " ORDER BY LOWER(w.name) ASC, w.id ASC";

    String REGISTER_COUNT = "SELECT COUNT(w) FROM Weapon w ";

    @Query(
            value = REGISTER_SELECT + NAME_FILTER + HAS_PERSON_FILTER + REGISTER_ORDER,
            countQuery = REGISTER_COUNT + NAME_FILTER + HAS_PERSON_FILTER
    )
    Page<RegisterRow> findPersonRegisterWeapons(@Param("name") String name, Pageable pageable);

    @Query(
            value = REGISTER_SELECT + NAME_FILTER + HAS_CITIZENSHIP_FILTER + REGISTER_ORDER,
            countQuery = REGISTER_COUNT + NAME_FILTER + HAS_CITIZENSHIP_FILTER
    )
    Page<RegisterRow> findCitizenshipRegisterWeapons(@Param("name") String name, Pageable pageable);

    @Query("""
        SELECT new de.uniwue.dachs.haeuserbuch_backend.DTO.Register.RegisterEntryRow(weapon.id, person.id, person.fullName)
        FROM Person person
        JOIN person.weapons weaponry
        JOIN weaponry.weapon weapon
        WHERE weapon.id IN :weaponIds
    """)
    List<RegisterEntryRow> findPersonEntries(@Param("weaponIds") List<Long> weaponIds);
}
