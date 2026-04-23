package edu.pja.s22734.spring04secutiry.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;


@Entity
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class Airplane {
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Long id;

    private String registrationNumber;
    private String model;

    private int maxSeats;
    private int maxFuelCapacity;
    private int yearManufactured;

    private LocalDate lastMaintenanceDate;
    private Boolean isAvailable;

    @ManyToOne
    @JoinColumn(name = "airline_id")
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private Airline airline;
}
