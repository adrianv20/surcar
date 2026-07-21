package com.surcar.main.dto;

import com.surcar.main.entity.Reservation;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ReservationDTO {

    private UUID id;

    @NotNull(message = "Vehicle ID is required")
    private UUID vehicleId;

    @NotNull(message = "Client ID is required")
    private UUID clientId;

    private VehicleSummaryDTO vehicleSummary;
    private ClientSummaryDTO clientSummary;

    private LocalDateTime reservationDate;

    @NotNull(message = "Expiration date is required")
    @Future(message = "Expiration date must be in the future")
    private LocalDateTime expirationDate;

    @NotNull(message = "Amount is required")
    @DecimalMin(value = "0.0", inclusive = false, message = "Amount must be greater than 0")
    private BigDecimal amount;

    @NotBlank(message = "Notes are required")
    @Size(max = 500, message = "Notes must not exceed 500 characters")
    private String notes;

    private Reservation.ReservationStatus status;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
