package com.surcar.main.service;

import com.surcar.main.dto.TraceabilityDTO;
import com.surcar.main.entity.Traceability;
import com.surcar.main.entity.User;
import com.surcar.main.entity.Vehicle;
import com.surcar.main.exception.ResourceNotFoundException;
import com.surcar.main.repository.TraceabilityRepository;
import com.surcar.main.repository.UserRepository;
import com.surcar.main.repository.VehicleRepository;
import lombok.AllArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@AllArgsConstructor
public class TraceabilityService {

    private final TraceabilityRepository traceabilityRepository;
    private final VehicleRepository vehicleRepository;
    private final UserRepository userRepository;
    private final NotificationService notificationService;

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
    public Page<TraceabilityDTO> getAllTraceability(Pageable pageable, Traceability.EventType eventType, String search) {
        return traceabilityRepository.findAllFiltered(eventType, search, pageable)
                .map(this::mapToDTO);
    }

    @Transactional
    public TraceabilityDTO createTraceabilityEvent(TraceabilityDTO dto) {
        Vehicle vehicle = null;
        if (dto.getVehicleId() != null) {
            vehicle = vehicleRepository.findById(dto.getVehicleId())
                    .orElseThrow(() -> new ResourceNotFoundException("Vehicle not found with id: " + dto.getVehicleId()));
        }

        User currentUser = getCurrentUser();

        Traceability traceability = Traceability.builder()
                .vehicle(vehicle)
                .eventType(dto.getEventType())
                .description(dto.getDescription())
                .eventDate(dto.getEventDate() != null ? dto.getEventDate() : LocalDateTime.now())
                .user(currentUser)
                .metadata(dto.getMetadata())
                .build();
        traceability.setDeleted(false);

        Traceability saved = traceabilityRepository.save(traceability);

        // Generate Notification
        try {
            String title = "Actividad del Concesionario";
            String notifType = "INFO";

            if (dto.getEventType() != null) {
                switch (dto.getEventType()) {
                    case CREATED:
                        title = "Nuevo Vehículo Registrado";
                        notifType = "INFO";
                        break;
                    case RESERVED:
                        title = "Vehículo Reservado";
                        notifType = "SUCCESS";
                        break;
                    case SOLD:
                        title = "Vehículo Vendido";
                        notifType = "SUCCESS";
                        break;
                    case PRICE_CHANGE:
                        title = "Cambio de Precio";
                        notifType = "INFO";
                        break;
                    case STATUS_CHANGE:
                        title = "Cambio de Estado";
                        notifType = "INFO";
                        break;
                    case CANCELLED:
                        title = "Reserva Cancelada";
                        notifType = "WARNING";
                        break;
                    case MAINTENANCE:
                        title = "Vehículo en Taller / Mantenimiento";
                        notifType = "INFO";
                        break;
                    case INSPECTION:
                        title = "Inspección Técnica Realizada";
                        notifType = "SUCCESS";
                        break;
                    default:
                        break;
                }
            }

            String vehicleInfo = vehicle != null ? (vehicle.getBrand() + " " + vehicle.getModel() + " (" + (vehicle.getPlate() != null ? vehicle.getPlate() : "Sin Placa") + ") - ") : "";
            notificationService.createNotification(title, vehicleInfo + dto.getDescription(), notifType);
        } catch (Exception e) {
            // Silence notification errors so it doesn't block the main event transaction
        }

        return mapToDTO(saved);
    }

    @Transactional
    public void deleteTraceability(UUID id) {
        Traceability traceability = traceabilityRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Traceability not found with id: " + id));
        if (traceability.getDeleted()) {
            throw new ResourceNotFoundException("Traceability not found with id: " + id);
        }
        traceability.setDeleted(true);
        traceabilityRepository.save(traceability);
    }

    private User getCurrentUser() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.isAuthenticated() && !(auth instanceof AnonymousAuthenticationToken)) {
            String email = auth.getName();
            return userRepository.findByEmail(email).orElse(null);
        }
        return null;
    }

    @Transactional(readOnly = true)
    public TraceabilityDTO getTraceabilityById(UUID id) {
        Traceability traceability = traceabilityRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Traceability not found with id: " + id));
        if (traceability.getDeleted()) {
            throw new ResourceNotFoundException("Traceability not found with id: " + id);
        }
        return mapToDTO(traceability);
    }

    private TraceabilityDTO mapToDTO(Traceability traceability) {
        return TraceabilityDTO.builder()
                .id(traceability.getId())
                .vehicleId(traceability.getVehicle() != null ? traceability.getVehicle().getId() : null)
                .eventType(traceability.getEventType())
                .description(traceability.getDescription())
                .eventDate(traceability.getEventDate())
                .userId(traceability.getUser() != null ? traceability.getUser().getId() : null)
                .userEmail(traceability.getUser() != null ? traceability.getUser().getEmail() : null)
                .userFullName(traceability.getUser() != null ? traceability.getUser().getFullName() : null)
                .metadata(traceability.getMetadata())
                .createdAt(traceability.getCreatedAt())
                .build();
    }
}
