package edu.pja.s22734.spring04secutiry.soap;

import edu.pja.s22734.soap.airlines.AddAirlineRequest;
import edu.pja.s22734.soap.airlines.AddAirlineResponse;
import edu.pja.s22734.soap.airlines.AirlineType;
import edu.pja.s22734.soap.airlines.GetAirlineByIdRequest;
import edu.pja.s22734.soap.airlines.GetAirlineByIdResponse;
import edu.pja.s22734.soap.airlines.GetAirlinesRequest;
import edu.pja.s22734.soap.airlines.GetAirlinesResponse;
import edu.pja.s22734.spring04secutiry.entity.Airline;
import edu.pja.s22734.spring04secutiry.repos.AirlineRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.ws.server.endpoint.annotation.Endpoint;
import org.springframework.ws.server.endpoint.annotation.PayloadRoot;
import org.springframework.ws.server.endpoint.annotation.RequestPayload;
import org.springframework.ws.server.endpoint.annotation.ResponsePayload;

import java.util.List;
import java.util.Optional;

@Endpoint
@RequiredArgsConstructor
public class AirlineEndpoint {

    private static final String NAMESPACE = "http://www.pja.edu/s22734/soap/airlines";

    private final AirlineRepository airlineRepository;

    @PayloadRoot(namespace = NAMESPACE, localPart = "GetAirlinesRequest")
    @ResponsePayload
    public GetAirlinesResponse getAirlines(@RequestPayload GetAirlinesRequest request) {
        GetAirlinesResponse response = new GetAirlinesResponse();
        List<Airline> airlines = airlineRepository.findAll();
        airlines.forEach(a -> response.getAirlines().add(toSoap(a)));
        return response;
    }

    @PayloadRoot(namespace = NAMESPACE, localPart = "GetAirlineByIdRequest")
    @ResponsePayload
    public GetAirlineByIdResponse getAirlineById(@RequestPayload GetAirlineByIdRequest request) {
        GetAirlineByIdResponse response = new GetAirlineByIdResponse();
        Optional<Airline> airline = airlineRepository.findById(request.getId());
        airline.ifPresent(a -> response.setAirline(toSoap(a)));
        return response;
    }

    @PayloadRoot(namespace = NAMESPACE, localPart = "AddAirlineRequest")
    @ResponsePayload
    public AddAirlineResponse addAirline(@RequestPayload AddAirlineRequest request) {
        Airline entity = toEntity(request.getAirline());
        airlineRepository.save(entity);
        AddAirlineResponse response = new AddAirlineResponse();
        response.setId(entity.getId());
        response.setMessage("Airline created with id: " + entity.getId());
        return response;
    }

    private AirlineType toSoap(Airline a) {
        AirlineType soap = new AirlineType();
        soap.setId(a.getId());
        soap.setName(a.getName());
        soap.setCountry(a.getCountry());
        soap.setIataCode(a.getIataCode());
        return soap;
    }

    private Airline toEntity(AirlineType soap) {
        return Airline.builder()
                .name(soap.getName())
                .country(soap.getCountry())
                .iataCode(soap.getIataCode())
                .build();
    }
}
