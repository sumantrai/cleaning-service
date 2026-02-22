package com.cleaningservice.repository;

import com.cleaningservice.domain.entity.Vehicle;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface VehicleRepository extends JpaRepository<Vehicle, Long> {

    @Query("SELECT v FROM Vehicle v LEFT JOIN FETCH v.cleaners c WHERE c.active = true")
    List<Vehicle> findAllWithActiveCleaners();
}
