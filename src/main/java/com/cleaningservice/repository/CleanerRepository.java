package com.cleaningservice.repository;

import com.cleaningservice.domain.entity.Cleaner;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface CleanerRepository extends JpaRepository<Cleaner, Long> {

    List<Cleaner> findByActiveTrue();

    List<Cleaner> findByVehicleIdAndActiveTrue(Long vehicleId);

    @Query("SELECT c FROM Cleaner c JOIN FETCH c.vehicle WHERE c.active = true ORDER BY c.vehicle.id, c.id")
    List<Cleaner> findAllActiveWithVehicle();

    @Query("SELECT c FROM Cleaner c WHERE c.vehicle.id = :vehicleId AND c.active = true ORDER BY c.id")
    List<Cleaner> findActiveByVehicleId(@Param("vehicleId") Long vehicleId);
}
