package edu.pja.s22734.spring04secutiry;

import edu.pja.s22734.spring04secutiry.entity.Airline;
import edu.pja.s22734.spring04secutiry.entity.Airplane;
import edu.pja.s22734.spring04secutiry.entity.UserEntity;
import edu.pja.s22734.spring04secutiry.repos.AirlineRepository;
import edu.pja.s22734.spring04secutiry.repos.AirplaneRepository;
import edu.pja.s22734.spring04secutiry.repos.userRepo;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.Arrays;

@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final userRepo userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AirlineRepository airlineRepository;
    private final AirplaneRepository airplaneRepository;

    @Override
    public void run(String... args) {
        if (userRepository.count() == 0) {
            userRepository.save(UserEntity.builder()
                    .firstName("Illia")
                    .lastName("Volchetskyi")
                    .email("Illia.Volchetskyi@someemail.com")
                    .password(passwordEncoder.encode("1234"))
                    .role("ROLE_USER")
                    .build());

            userRepository.save(UserEntity.builder()
                    .firstName("Artur")
                    .lastName("Admin")
                    .email("Artur.Admin@someemail.com")
                    .password(passwordEncoder.encode("admin123"))
                    .role("ROLE_ADMIN")
                    .build());

            userRepository.save(UserEntity.builder()
                    .firstName("Maria")
                    .lastName("FlightOps")
                    .email("Maria.FlightOps@someemail.com")
                    .password(passwordEncoder.encode("flight123"))
                    .role("ROLE_FLIGHT_MANAGER")
                    .build());
        }

        if (airlineRepository.count() == 0 || airplaneRepository.count() == 0) {
            airplaneRepository.deleteAll();
            airlineRepository.deleteAll();

            // Airlines
            Airline ryanair = Airline.builder()
                    .name("Ryanair")
                    .country("Ireland")
                    .iataCode("FR")
                    .build();

            Airline lot = Airline.builder()
                    .name("LOT Polish Airlines")
                    .country("Poland")
                    .iataCode("LO")
                    .build();

            Airline lufthansa = Airline.builder()
                    .name("Lufthansa")
                    .country("Germany")
                    .iataCode("LH")
                    .build();

            airlineRepository.saveAll(Arrays.asList(ryanair, lot, lufthansa));

            // Ryanair planes
            Airplane airplane1 = Airplane.builder()
                    .registrationNumber("EI-DLB")
                    .model("Boeing 737-800")
                    .maxSeats(189)
                    .maxFuelCapacity(26020)
                    .yearManufactured(2005)
                    .lastMaintenanceDate(LocalDate.of(2025, 11, 15))
                    .isAvailable(true)
                    .airline(ryanair)
                    .build();

            Airplane airplane2 = Airplane.builder()
                    .registrationNumber("EI-FRH")
                    .model("Boeing 737-800")
                    .maxSeats(189)
                    .maxFuelCapacity(26020)
                    .yearManufactured(2015)
                    .lastMaintenanceDate(LocalDate.of(2026, 1, 20))
                    .isAvailable(true)
                    .airline(ryanair)
                    .build();

            // LOT planes
            Airplane airplane3 = Airplane.builder()
                    .registrationNumber("SP-LRA")
                    .model("Boeing 787-8 Dreamliner")
                    .maxSeats(252)
                    .maxFuelCapacity(126920)
                    .yearManufactured(2012)
                    .lastMaintenanceDate(LocalDate.of(2025, 9, 10))
                    .isAvailable(true)
                    .airline(lot)
                    .build();

            Airplane airplane4 = Airplane.builder()
                    .registrationNumber("SP-LDE")
                    .model("Embraer E170")
                    .maxSeats(76)
                    .maxFuelCapacity(9428)
                    .yearManufactured(2008)
                    .lastMaintenanceDate(LocalDate.of(2025, 6, 5))
                    .isAvailable(false)
                    .airline(lot)
                    .build();

            // Lufthansa planes
            Airplane airplane5 = Airplane.builder()
                    .registrationNumber("D-AIMC")
                    .model("Airbus A380-800")
                    .maxSeats(509)
                    .maxFuelCapacity(320000)
                    .yearManufactured(2010)
                    .lastMaintenanceDate(LocalDate.of(2026, 2, 28))
                    .isAvailable(true)
                    .airline(lufthansa)
                    .build();

            Airplane airplane6 = Airplane.builder()
                    .registrationNumber("D-AIZQ")
                    .model("Airbus A320-200")
                    .maxSeats(168)
                    .maxFuelCapacity(24210)
                    .yearManufactured(2013)
                    .lastMaintenanceDate(LocalDate.of(2025, 12, 1))
                    .isAvailable(true)
                    .airline(lufthansa)
                    .build();

            // Unassigned airplanes (no airline) — for testing POST assignment endpoint
            Airplane airplane7 = Airplane.builder()
                    .registrationNumber("9H-QAD")
                    .model("Airbus A320neo")
                    .maxSeats(186)
                    .maxFuelCapacity(26730)
                    .yearManufactured(2021)
                    .lastMaintenanceDate(LocalDate.of(2026, 3, 10))
                    .isAvailable(true)
                    .build();

            Airplane airplane8 = Airplane.builder()
                    .registrationNumber("OE-LBX")
                    .model("Boeing 767-300ER")
                    .maxSeats(211)
                    .maxFuelCapacity(91380)
                    .yearManufactured(2018)
                    .lastMaintenanceDate(LocalDate.of(2025, 8, 22))
                    .isAvailable(true)
                    .build();

            airplaneRepository.saveAll(Arrays.asList(airplane1, airplane2, airplane3, airplane4, airplane5, airplane6, airplane7, airplane8));
        }
    }
}
