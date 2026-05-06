package com.surcar.main.repository;

import com.surcar.main.entity.Reservation;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface ReservationRepository extends JpaRepository<Reservation, UUID> {

    @Query("SELECT r FROM Reservation r WHERE r.deleted = false AND r.vehicle.id = :vehicleId")
    List<Reservation> findByVehicleId(@Param("vehicleId") UUID vehicleId);

    @Query("SELECT r FROM Reservation r WHERE r.deleted = false AND r.client.id = :clientId")
    Page<Reservation> findByClientId(@Param("clientId") UUID clientId, Pageable pageable);

    @Query("SELECT r FROM Reservation r WHERE r.deleted = false")
    Page<Reservation> findAllNotDeleted(Pageable pageable);
}
