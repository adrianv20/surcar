package com.surcar.main.repository;

import com.surcar.main.entity.Sale;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.UUID;

@Repository
public interface SaleRepository extends JpaRepository<Sale, UUID> {

    @Query("SELECT s FROM Sale s WHERE s.deleted = false AND s.vehicle.id = :vehicleId")
    Page<Sale> findByVehicleId(@Param("vehicleId") UUID vehicleId, Pageable pageable);

    @Query("SELECT s FROM Sale s WHERE s.deleted = false AND s.seller.id = :sellerId")
    Page<Sale> findBySellerId(@Param("sellerId") UUID sellerId, Pageable pageable);

    @Query("SELECT s FROM Sale s WHERE s.deleted = false AND s.saleDate BETWEEN :startDate AND :endDate")
    Page<Sale> findByDateRange(
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate,
            Pageable pageable);

    @Query("SELECT s FROM Sale s WHERE s.deleted = false")
    Page<Sale> findAllNotDeleted(Pageable pageable);
}
