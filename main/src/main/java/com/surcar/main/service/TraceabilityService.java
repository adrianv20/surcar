package com.surcar.main.service;

import com.surcar.main.dto.TraceabilityDTO;
import com.surcar.main.entity.Traceability;
import com.surcar.main.exception.ResourceNotFoundException;
import com.surcar.main.repository.TraceabilityRepository;
import com.surcar.main.repository.VehicleRepository;
import lombok.AllArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@AllArgsConstructor
public class TraceabilityService {

    private final TraceabilityRepository traceabilityRepository;
    private final VehicleRepository vehicleRepository;

    @Transactional(readOnly = true)
    public List<TraceabilityDTO> getVehicleTraceability(UUID vehicleId) {
        // Validate vehicle exists
        if (!vehicleRepository.existsById(vehicleId)) {
            throw new ResourceNotFoundException("Vehicle not found with id: " + vehicleId);
        }

        return traceabilityRepository.findByVehicleIdOrderByDateDesc(vehicleId)
                .stream()
                .map(this::mapToDTO)
                .toList();
    }

    @Transactional(readOnly = true)
    public Page<TraceabilityDTO> getVehicleTraceabilityPaginated(UUID vehicleId, Pageable pageable) {
        // Validate vehicle exists
        if (!vehicleRepository.existsById(vehicleId)) {
            throw new ResourceNotFoundException("Vehicle not found with id: " + vehicleId);
        }

        return traceabilityRepository.findByVehicleId(vehicleId, pageable)
                .map(this::mapToDTO);
    }

    @Transactional(readOnly = true)
    public TraceabilityDTO getTraceabilityById(UUID id) {
        Traceability traceability = traceabilityRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Traceability not found with id: " + id));

        return mapToDTO(traceability);
    }

    private TraceabilityDTO mapToDTO(Traceability traceability) {
        return TraceabilityDTO.builder()
                .id(traceability.getId())
                .vehicleId(traceability.getVehicle().getId())
                .eventType(traceability.getEventType())
                .description(traceability.getDescription())
                .eventDate(traceability.getEventDate())
                .userId(traceability.getUser() != null ? traceability.getUser().getId() : null)
                .metadata(traceability.getMetadata())
                .createdAt(traceability.getCreatedAt())
                .build();
    }
}
