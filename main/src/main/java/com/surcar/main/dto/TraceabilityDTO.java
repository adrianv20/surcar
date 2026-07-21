package com.surcar.main.dto;

import com.surcar.main.entity.Traceability;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TraceabilityDTO {

    private UUID id;

    private UUID vehicleId;

    private Traceability.EventType eventType;

    private String description;

    private LocalDateTime eventDate;

    private UUID userId;

    private String userEmail;

    private String userFullName;

    private String metadata;

    private LocalDateTime createdAt;
}
