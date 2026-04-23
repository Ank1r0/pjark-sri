package edu.pja.s22734.spring04secutiry.repos;

import edu.pja.s22734.spring04secutiry.entity.Airline;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AirlineRepository extends JpaRepository<Airline, Long> {
    List<Airline> findAll();
}
