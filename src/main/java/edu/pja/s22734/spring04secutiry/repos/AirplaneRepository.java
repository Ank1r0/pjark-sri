package edu.pja.s22734.spring04secutiry.repos;

import edu.pja.s22734.spring04secutiry.entity.Airplane;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AirplaneRepository extends JpaRepository<Airplane, Long> {
    List<Airplane> findAll();

    List<Airplane> findByAirline_Id(Long airlineId);
}
