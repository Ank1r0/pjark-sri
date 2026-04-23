package edu.pja.s22734.spring04secutiry.entity;


import jakarta.persistence.*;
import lombok.*;

import java.util.Set;

@Entity
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class Airline {
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Long id;

    private String name;
    private String country;
    private String iataCode;

    @OneToMany(mappedBy = "airline")
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private Set<Airplane> airplaneSet;
}
