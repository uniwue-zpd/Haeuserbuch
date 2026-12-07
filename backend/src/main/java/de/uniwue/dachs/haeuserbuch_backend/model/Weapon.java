package de.uniwue.dachs.haeuserbuch_backend.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.util.Set;

@Entity
@Table(name = "WEAPON")
@Getter
@Setter
public class Weapon extends BaseEntity {
    private String name;

    @ElementCollection(targetClass = String.class)
    @CollectionTable(name = "weapon_alt_names", joinColumns = @JoinColumn(name = "weapon_id"))
    private Set<String> altNames;

    @Column(columnDefinition = "TEXT")
    private String description;
}
