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

    @Query("SELECT t FROM Traceability t WHERE t.deleted = false AND t.vehicle.id = :vehicleId ORDER BY t.eventDate DESC")
    List<Traceability> findByVehicleIdOrderByDateDesc(@Param("vehicleId") UUID vehicleId);

    @Query("SELECT t FROM Traceability t WHERE t.deleted = false AND t.vehicle.id = :vehicleId ORDER BY t.eventDate DESC")
    Page<Traceability> findByVehicleId(
            @Param("vehicleId") UUID vehicleId,
            Pageable pageable);

    @Query("""
        SELECT t FROM Traceability t 
        WHERE t.deleted = false
          AND (:eventType IS NULL OR t.eventType = :eventType)
          AND (:search IS NULL OR :search = '' OR LOWER(t.description) LIKE LOWER(CONCAT('%', :search, '%')) 
               OR (t.vehicle IS NOT NULL AND (
                   LOWER(t.vehicle.brand) LIKE LOWER(CONCAT('%', :search, '%')) 
                   OR LOWER(t.vehicle.model) LIKE LOWER(CONCAT('%', :search, '%'))
                   OR LOWER(t.vehicle.plate) LIKE LOWER(CONCAT('%', :search, '%'))
               )))
    """)
    Page<Traceability> findAllFiltered(
            @Param("eventType") Traceability.EventType eventType,
            @Param("search") String search,
            Pageable pageable);
}
