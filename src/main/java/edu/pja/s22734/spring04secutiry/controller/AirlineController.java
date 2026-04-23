package edu.pja.s22734.spring04secutiry.controller;


import edu.pja.s22734.spring04secutiry.dto.AirlineDTO;
import edu.pja.s22734.spring04secutiry.dto.AirlineDetailsDTO;
import edu.pja.s22734.spring04secutiry.dto.AirplaneDTO;
import edu.pja.s22734.spring04secutiry.entity.Airline;
import edu.pja.s22734.spring04secutiry.entity.Airplane;
import edu.pja.s22734.spring04secutiry.repos.AirlineRepository;
import edu.pja.s22734.spring04secutiry.repos.AirplaneRepository;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.hateoas.Link;
import org.springframework.hateoas.server.mvc.WebMvcLinkBuilder;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/airlines")
@RequiredArgsConstructor
public class AirlineController {
    public final AirplaneRepository airplaneRepository;
    private final AirlineRepository airlineRepository;
    private final ModelMapper modelMapper;

    @GetMapping
    public ResponseEntity<List<AirlineDTO>> getAllAirlines()
    {
        List<Airline> all = airlineRepository.findAll();

        List<AirlineDTO> result =  all.stream().map(airline -> modelMapper.map(airline, AirlineDTO.class))
                .toList();

        result.forEach(airlineDTO -> {

            Link airlineSelfLink = WebMvcLinkBuilder.linkTo(WebMvcLinkBuilder.methodOn(AirlineController.class)
                    .getAirlineDetailsByIdWithAirplanes(airlineDTO.getId())).withSelfRel();

            Link airplanesLink = WebMvcLinkBuilder.linkTo(WebMvcLinkBuilder.methodOn(AirlineController.class)
                            .getAirplanesByAirlineID(airlineDTO.getId()))
                            .withRel("airplanes");


            airlineDTO.add(airlineSelfLink);
            airlineDTO.add(airplanesLink);

        });
        return ResponseEntity.ok().body(result);
    }

    private AirlineDTO convertToDto(Airline e) {
        return modelMapper.map(e, AirlineDTO.class);
    }
    private Airline convertToEntity(AirlineDTO dto) {
        return modelMapper.map(dto, Airline.class);
    }

    @DeleteMapping("/{airlineID}")
    @PreAuthorize("hasAnyRole('ADMIN', 'FLIGHT_MANAGER')")
    public ResponseEntity deleleAirplane(@PathVariable Long airlineID)
    {
        boolean found = airlineRepository.existsById(airlineID);

        if(found)
        {
            List<Airplane> linkedAirplanes = airplaneRepository.findByAirline_Id(airlineID);

            linkedAirplanes.forEach(airplane -> airplane.setAirline(null));

            airlineRepository.deleteById(airlineID);
            return new ResponseEntity(HttpStatus.NO_CONTENT);
        }
        else
        {
            return new ResponseEntity(HttpStatus.NOT_FOUND);
        }
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'FLIGHT_MANAGER')")
    public ResponseEntity<Void> saveNewAirline(@RequestBody @Valid AirlineDTO airline)
    {
        Airline entity = convertToEntity(airline);
        airlineRepository.save(entity);
        HttpHeaders headers = new HttpHeaders();
        URI location = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(entity.getId())
                .toUri(); headers.add("Location",location.toString());

        return new ResponseEntity<>(headers,HttpStatus.CREATED);
    }

    @GetMapping("/{airlineID}")
    public ResponseEntity<AirlineDetailsDTO> getAirlineDetailsByIdWithAirplanes(@PathVariable Long airlineID)
    {
        Optional<Airline> airline = airlineRepository.findById(airlineID);

        if(airline.isEmpty())
            return ResponseEntity.notFound().build();

        return ResponseEntity.ok().body(modelMapper.map(airline.get(), AirlineDetailsDTO.class));
    }

    @PostMapping("/{AirlineID}/airplanes/{AirplaneID}")
    @PreAuthorize("hasAnyRole('ADMIN', 'FLIGHT_MANAGER')")
    public ResponseEntity<String> addAirplaneToAirline(@PathVariable Long AirplaneID,@PathVariable  Long AirlineID) {

        Optional<Airplane> airplaneOptional = airplaneRepository.findById(AirplaneID);
        Optional<Airline> airlineOptional = airlineRepository.findById(AirlineID);

        if(airlineOptional.isEmpty())
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Airline with id: '"+ AirlineID +"' not found");
        if(airplaneOptional.isEmpty())
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Airplane with id: '"+ AirplaneID +"' not found");

        Airline airline = airlineOptional.get();
        Airplane airplane = airplaneOptional.get();

        airplane.setAirline(airline);
        airplaneRepository.save(airplane);

        return ResponseEntity.status(HttpStatus.OK).body("Airplane with ID:"+ AirplaneID +" has been added to the Airline with ID: "+AirlineID);
    }

    @DeleteMapping("/{AirlineID}/airplanes/{AirplaneID}")
    @PreAuthorize("hasAnyRole('ADMIN', 'FLIGHT_MANAGER')")
    public ResponseEntity<String> removeAirplaneFromAirline(@PathVariable Long AirplaneID,@PathVariable  Long AirlineID) {

        Optional<Airplane> airplaneOptional = airplaneRepository.findById(AirplaneID);
        Optional<Airline> airlineOptional = airlineRepository.findById(AirlineID);

        if(airlineOptional.isEmpty())
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Airline with id: '"+ AirlineID +"' not found");
        if(airplaneOptional.isEmpty())
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Airplane with id: '"+ AirplaneID +"' not found");

        Airline airline = airlineOptional.get();
        Airplane airplane = airplaneOptional.get();

        if(airplane.getAirline() != null)
        {
            airplane.setAirline(null);
            airplaneRepository.save(airplane);

            return ResponseEntity.status(HttpStatus.OK).body("Airplane with ID:"+ AirplaneID +" has been removed from the Airline with ID: "+AirlineID);

        }
        else {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Airplane with id: '"+ AirplaneID +
                    " not linked to the Airline with ID: "+ AirlineID);
        }
    }

    @PutMapping("/{airlineID}")
    @PreAuthorize("hasAnyRole('ADMIN', 'FLIGHT_MANAGER')")
    public ResponseEntity updateAirplane(@PathVariable Long airlineID,@RequestBody @Valid AirlineDTO airlineDTO)
    {

        Optional<Airline> currentAirline = airlineRepository.findById(airlineID);

        if(currentAirline.isEmpty())
        {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }

        Airline entity = convertToEntity(airlineDTO);
        entity.setId(airlineID);
        airlineRepository.save(entity);

        return ResponseEntity.status(HttpStatus.OK).build();

    }

    @GetMapping("/{airlineID}/airplanes")
    public ResponseEntity<List<AirplaneDTO>> getAirplanesByAirlineID(@PathVariable Long airlineID)
    {
        if(airlineRepository.findById(airlineID).isEmpty())
        {
            return  ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }
        List<Airplane> airplanesByEmpId = airplaneRepository.findByAirline_Id(airlineID);
        List<AirplaneDTO> airplaneDTOS = airplanesByEmpId.stream().map(airplane -> modelMapper.map(airplane,AirplaneDTO.class)).toList();

        return ResponseEntity.ok().body(airplaneDTOS);
    }


}
