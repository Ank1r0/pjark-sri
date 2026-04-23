package edu.pja.s22734.spring04secutiry.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Set;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class AirlineDetailsDTO {
    private Long Id;

    private String name;
    private String country;
    private String iataCode;

    private Set<AirplaneDTO> airplaneSet;
}
