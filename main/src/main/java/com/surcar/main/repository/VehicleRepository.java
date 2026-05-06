package com.surcar.main.repository;

import com.surcar.main.entity.Vehicle;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface VehicleRepository extends JpaRepository<Vehicle, UUID> {

    Optional<Vehicle> findByVin(String vin);

    Optional<Vehicle> findByPlate(String plate);

    @Query("SELECT v FROM Vehicle v WHERE v.deleted = false AND v.status = :status")
    Page<Vehicle> findByStatusAndNotDeleted(
            @Param("status") Vehicle.VehicleStatus status,
            Pageable pageable);

    @Query("SELECT v FROM Vehicle v WHERE v.deleted = false")
    Page<Vehicle> findAllNotDeleted(Pageable pageable);

    List<Vehicle> findByBrandAndModelAndDeletedFalse(String brand, String model);
}
