package com.ahmedyassin.TravelSmart.entities;


import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.GenericGenerator;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Getter
@Setter
@Table(name = "pays")
public class Pays {

    @Id
    @GeneratedValue(generator = "uuid2")
    @GenericGenerator(name = "uuid2", strategy = "uuid2")
    @Column(name = "id", unique = true, nullable = false)
    private UUID id;

    @Column(nullable = false)
    private String nom;

    // Relation ManyToMany inversée avec Circuit
    @ManyToMany(mappedBy = "pays")
    private List<Circuit> circuits = new ArrayList<>();
}

