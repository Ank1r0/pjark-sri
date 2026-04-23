package edu.pja.s22734.spring04secutiry.dto;


import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.validator.constraints.Length;

import java.time.LocalDate;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class AirplaneDTO {

    private Long id;

    @NotBlank
    @Length(min = 3, max = 20)
    private String registrationNumber;
    @NotBlank
    @Length(min = 3, max = 20)
    private String model;


    @Min(value = 0, message = "The value must be positive")
    private int maxSeats;

    @Min(value = 0, message = "The value must be positive")
    private int maxFuelCapacity;

    @Min(value = 0, message = "The value must be positive")

    private int yearManufactured;

    @NotNull
    @Past
    private LocalDate lastMaintenanceDate;

    private Boolean isAvailable;

}
