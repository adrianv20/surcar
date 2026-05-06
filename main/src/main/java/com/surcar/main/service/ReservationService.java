package com.surcar.main.service;

import com.surcar.main.dto.ReservationDTO;
import com.surcar.main.entity.*;
import com.surcar.main.exception.ResourceNotFoundException;
import com.surcar.main.exception.ValidationException;
import com.surcar.main.repository.*;
import lombok.AllArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
@AllArgsConstructor
public class ReservationService {

    private final ReservationRepository reservationRepository;
    private final VehicleRepository vehicleRepository;
    private final ClientRepository clientRepository;
    private final TraceabilityRepository traceabilityRepository;

    @Transactional
    public ReservationDTO createReservation(ReservationDTO reservationDTO) {
        // Validate vehicle exists
        Vehicle vehicle = vehicleRepository.findById(reservationDTO.getVehicleId())
                .orElseThrow(() -> new ResourceNotFoundException("Vehicle not found"));

        // Validate vehicle is not sold
        if (vehicle.getStatus() == Vehicle.VehicleStatus.SOLD) {
            throw new ValidationException("Cannot reserve a sold vehicle");
        }

        // Validate client exists
        Client client = clientRepository.findById(reservationDTO.getClientId())
                .orElseThrow(() -> new ResourceNotFoundException("Client not found"));

        // Validate dates
        if (reservationDTO.getExpirationDate().isBefore(LocalDateTime.now())) {
            throw new ValidationException("Expiration date must be in the future");
        }

        Reservation reservation = Reservation.builder()
                .vehicle(vehicle)
                .client(client)
                .reservationDate(LocalDateTime.now())
                .expirationDate(reservationDTO.getExpirationDate())
                .amount(reservationDTO.getAmount())
                .status(Reservation.ReservationStatus.ACTIVE)
                .notes(reservationDTO.getNotes())
                .build();
        reservation.setDeleted(false);

        Reservation savedReservation = reservationRepository.save(reservation);

        // Update vehicle status
        vehicle.setStatus(Vehicle.VehicleStatus.RESERVED);
        vehicleRepository.save(vehicle);

        // Create traceability event
        createTraceabilityEvent(vehicle, Traceability.EventType.RESERVED,
                "Vehicle reserved by client: " + client.getFullName());

        return mapToDTO(savedReservation);
    }

    @Transactional(readOnly = true)
    public Page<ReservationDTO> getAllReservations(Pageable pageable) {
        return reservationRepository.findAllNotDeleted(pageable)
                .map(this::mapToDTO);
    }

    @Transactional(readOnly = true)
    public Page<ReservationDTO> getReservationsByClient(UUID clientId, Pageable pageable) {
        return reservationRepository.findByClientId(clientId, pageable)
                .map(this::mapToDTO);
    }

    @Transactional(readOnly = true)
    public ReservationDTO getReservationById(UUID id) {
        Reservation reservation = reservationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Reservation not found with id: " + id));

        if (reservation.getDeleted()) {
            throw new ResourceNotFoundException("Reservation not found with id: " + id);
        }

        return mapToDTO(reservation);
    }

    @Transactional
    public void cancelReservation(UUID id) {
        Reservation reservation = reservationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Reservation not found with id: " + id));

        // Update reservation status
        reservation.setStatus(Reservation.ReservationStatus.CANCELLED);
        reservationRepository.save(reservation);

        // Update vehicle status back to available
        Vehicle vehicle = reservation.getVehicle();
        vehicle.setStatus(Vehicle.VehicleStatus.AVAILABLE);
        vehicleRepository.save(vehicle);

        // Create traceability event
        createTraceabilityEvent(vehicle, Traceability.EventType.CANCELLED,
                "Reservation cancelled");
    }

    private void createTraceabilityEvent(Vehicle vehicle, Traceability.EventType eventType, String description) {
        Traceability traceability = Traceability.builder()
                .vehicle(vehicle)
                .eventType(eventType)
                .description(description)
                .eventDate(LocalDateTime.now())
                .build();

        traceabilityRepository.save(traceability);
    }

    private ReservationDTO mapToDTO(Reservation reservation) {
        return ReservationDTO.builder()
                .id(reservation.getId())
                .vehicleId(reservation.getVehicle().getId())
                .clientId(reservation.getClient().getId())
                .reservationDate(reservation.getReservationDate())
                .expirationDate(reservation.getExpirationDate())
                .amount(reservation.getAmount())
                .status(reservation.getStatus())
                .notes(reservation.getNotes())
                .createdAt(reservation.getCreatedAt())
                .updatedAt(reservation.getUpdatedAt())
                .build();
    }
}
