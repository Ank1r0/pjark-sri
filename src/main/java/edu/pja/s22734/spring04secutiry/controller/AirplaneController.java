package edu.pja.s22734.spring04secutiry.controller;

import edu.pja.s22734.spring04secutiry.dto.AirplaneDTO;
import edu.pja.s22734.spring04secutiry.entity.Airplane;
import edu.pja.s22734.spring04secutiry.repos.AirplaneRepository;
import jakarta.validation.Valid;
import org.modelmapper.ModelMapper;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/airplanes")
public class AirplaneController {
    private AirplaneRepository airplaneRepository;
    private ModelMapper modelMapper;

    public AirplaneController(AirplaneRepository airplaneRepository, ModelMapper modelMapper)
    {
        this.airplaneRepository = airplaneRepository;
        this.modelMapper = modelMapper;
    }

    private AirplaneDTO convertToDto(Airplane e) {
        return modelMapper.map(e, AirplaneDTO.class);
    }
    private Airplane convertToEntity(AirplaneDTO dto) {
        return modelMapper.map(dto, Airplane.class);
    }
    @GetMapping
    public ResponseEntity<Collection<AirplaneDTO>> getAirplanes()
    {
        List<Airplane> allAirplanes = airplaneRepository.findAll();
        List<AirplaneDTO> result = allAirplanes.stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());

        return new ResponseEntity<>(result, HttpStatus.OK);
    }

    @GetMapping("/{airplaneId}")
    public ResponseEntity<AirplaneDTO> getAirplaneById(@PathVariable Long airplaneId)
    {
        Optional<Airplane> airplane = airplaneRepository.findById(airplaneId);

        if(airplane.isPresent())
        {
            AirplaneDTO airplaneDTO = convertToDto(airplane.get());
            return new ResponseEntity<>(airplaneDTO,HttpStatus.OK);
        }
        else
        {
            return new ResponseEntity<>((HttpHeaders) null,HttpStatus.NOT_FOUND);
        }
    }



    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'FLIGHT_MANAGER')")
    public ResponseEntity saveNewAirplane(@RequestBody @Valid AirplaneDTO airplane)
    {
        Airplane entity = convertToEntity(airplane);
        airplaneRepository.save(entity);
        HttpHeaders headers = new HttpHeaders();
        URI location = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(entity.getId())
                .toUri(); headers.add("Location",location.toString());


        return new ResponseEntity(headers,HttpStatus.CREATED);
    }

    @PutMapping("/{planeId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'FLIGHT_MANAGER')")
    public ResponseEntity updateAirplane(@PathVariable Long planeId,
                                         @RequestBody @Valid AirplaneDTO airplaneDTO)
    {
        Optional<Airplane> currentAirplane = airplaneRepository.findById(planeId);
        if(currentAirplane.isPresent())
        {
            airplaneDTO.setId(planeId);
            Airplane entity = convertToEntity(airplaneDTO);
            airplaneRepository.save(entity);
            return new ResponseEntity<>(HttpStatus.NO_CONTENT);
        }
        else
        {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
    }

    @DeleteMapping("/{planeId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'FLIGHT_MANAGER')")
    public ResponseEntity deleleAirplane(@PathVariable Long planeId)
    {
        boolean found = airplaneRepository.existsById(planeId);

        if(found)
        {
            airplaneRepository.deleteById(planeId);
            return new ResponseEntity(HttpStatus.NO_CONTENT);
        }
        else
        {
            return new ResponseEntity(HttpStatus.NOT_FOUND);
        }
    }
}
