package com.surcar.main.repository;

import com.surcar.main.entity.Traceability;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface TraceabilityRepository extends JpaRepository<Traceability, UUID> {

    @Query("SELECT t FROM Traceability t WHERE t.vehicle.id = :vehicleId ORDER BY t.eventDate DESC")
    List<Traceability> findByVehicleIdOrderByDateDesc(@Param("vehicleId") UUID vehicleId);

    @Query("SELECT t FROM Traceability t WHERE t.vehicle.id = :vehicleId ORDER BY t.eventDate DESC")
    Page<Traceability> findByVehicleId(
            @Param("vehicleId") UUID vehicleId,
            Pageable pageable);
}
