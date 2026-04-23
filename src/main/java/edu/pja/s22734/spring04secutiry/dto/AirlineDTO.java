package edu.pja.s22734.spring04secutiry.dto;


import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.validator.constraints.Length;
import org.springframework.hateoas.RepresentationModel;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class AirlineDTO extends RepresentationModel<AirlineDTO> {
    private Long Id;

    @NotBlank
    @Length(min = 2, max = 60)
    private String name;

    @NotBlank
    @Length(min = 2, max = 60)
    private String country;

    @NotBlank
    @Length(min = 2, max = 60)
    private String iataCode;
}
