package com.surcar.main.service;

import com.surcar.main.dto.VehicleDTO;
import com.surcar.main.entity.Traceability;
import com.surcar.main.entity.Vehicle;
import com.surcar.main.exception.ResourceNotFoundException;
import com.surcar.main.exception.ValidationException;
import com.surcar.main.repository.TraceabilityRepository;
import com.surcar.main.repository.VehicleRepository;
import lombok.AllArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
@AllArgsConstructor
public class VehicleService {

    private final VehicleRepository vehicleRepository;
    private final TraceabilityRepository traceabilityRepository;

    @Transactional
    public VehicleDTO createVehicle(VehicleDTO vehicleDTO) {
        // Validate VIN and Plate are unique
        if (vehicleRepository.findByVin(vehicleDTO.getVin()).isPresent()) {
            throw new ValidationException("Vehicle with this VIN already exists");
        }
        if (vehicleRepository.findByPlate(vehicleDTO.getPlate()).isPresent()) {
            throw new ValidationException("Vehicle with this plate already exists");
        }

        Vehicle vehicle = Vehicle.builder()
                .brand(vehicleDTO.getBrand())
                .model(vehicleDTO.getModel())
                .year(vehicleDTO.getYear())
                .vin(vehicleDTO.getVin())
                .plate(vehicleDTO.getPlate())
                .price(vehicleDTO.getPrice())
                .color(vehicleDTO.getColor())
                .kilometers(vehicleDTO.getKilometers())
                .description(vehicleDTO.getDescription())
                .status(Vehicle.VehicleStatus.AVAILABLE)
                .engine(vehicleDTO.getEngine())
                .version(vehicleDTO.getVersion())
                .transmission(vehicleDTO.getTransmission())
                .sheetTechnicalData(vehicleDTO.getSheetTechnicalData())
                .condition(vehicleDTO.getCondition())
                .imageUrl(vehicleDTO.getImageUrl())
                .thumbnailUrl(vehicleDTO.getThumbnailUrl())
                .videoUrl(vehicleDTO.getVideoUrl())
                .build();
        vehicle.setDeleted(false);

        Vehicle savedVehicle = vehicleRepository.save(vehicle);

        // Create traceability event
        createTraceabilityEvent(savedVehicle, Traceability.EventType.CREATED, "Vehicle created");

        return mapToDTO(savedVehicle);
    }

    @Transactional(readOnly = true)
    public Page<VehicleDTO> getAllVehicles(Pageable pageable) {
        return vehicleRepository.findAllNotDeleted(pageable)
                .map(this::mapToDTO);
    }

    @Transactional(readOnly = true)
    public Page<VehicleDTO> getVehiclesByStatus(Vehicle.VehicleStatus status, Pageable pageable) {
        return vehicleRepository.findByStatusAndNotDeleted(status, pageable)
                .map(this::mapToDTO);
    }

    @Transactional(readOnly = true)
    public VehicleDTO getVehicleById(UUID id) {
        Vehicle vehicle = vehicleRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Vehicle not found with id: " + id));

        if (vehicle.getDeleted()) {
            throw new ResourceNotFoundException("Vehicle not found with id: " + id);
        }

        return mapToDTO(vehicle);
    }

    @Transactional
    public VehicleDTO updateVehicle(UUID id, VehicleDTO vehicleDTO) {
        Vehicle vehicle = vehicleRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Vehicle not found with id: " + id));

        if (vehicle.getDeleted()) {
            throw new ResourceNotFoundException("Vehicle not found with id: " + id);
        }

        // Validate VIN if changed
        if (!vehicle.getVin().equals(vehicleDTO.getVin()) &&
                vehicleRepository.findByVin(vehicleDTO.getVin()).isPresent()) {
            throw new ValidationException("Vehicle with this VIN already exists");
        }

        // Validate Plate if changed
        if (!vehicle.getPlate().equals(vehicleDTO.getPlate()) &&
                vehicleRepository.findByPlate(vehicleDTO.getPlate()).isPresent()) {
            throw new ValidationException("Vehicle with this plate already exists");
        }

        // Update fields
        vehicle.setBrand(vehicleDTO.getBrand());
        vehicle.setModel(vehicleDTO.getModel());
        vehicle.setYear(vehicleDTO.getYear());
        vehicle.setPrice(vehicleDTO.getPrice());
        vehicle.setColor(vehicleDTO.getColor());
        vehicle.setKilometers(vehicleDTO.getKilometers());
        vehicle.setDescription(vehicleDTO.getDescription());
        vehicle.setEngine(vehicleDTO.getEngine());
        vehicle.setVersion(vehicleDTO.getVersion());
        vehicle.setTransmission(vehicleDTO.getTransmission());
        vehicle.setSheetTechnicalData(vehicleDTO.getSheetTechnicalData());
        vehicle.setCondition(vehicleDTO.getCondition());
        vehicle.setImageUrl(vehicleDTO.getImageUrl());
        vehicle.setThumbnailUrl(vehicleDTO.getThumbnailUrl());
        vehicle.setVideoUrl(vehicleDTO.getVideoUrl());

        Vehicle updatedVehicle = vehicleRepository.save(vehicle);

        // Create traceability event
        createTraceabilityEvent(updatedVehicle, Traceability.EventType.STATUS_CHANGE, "Vehicle updated");

        return mapToDTO(updatedVehicle);
    }

    @Transactional
    public void deleteVehicle(UUID id) {
        Vehicle vehicle = vehicleRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Vehicle not found with id: " + id));

        vehicle.setDeleted(true);
        vehicleRepository.save(vehicle);

        // Create traceability event
        createTraceabilityEvent(vehicle, Traceability.EventType.OTHER, "Vehicle deleted (soft delete)");
    }

    @Transactional
    public void updateVehicleStatus(UUID vehicleId, Vehicle.VehicleStatus status) {
        Vehicle vehicle = vehicleRepository.findById(vehicleId)
                .orElseThrow(() -> new ResourceNotFoundException("Vehicle not found with id: " + vehicleId));

        vehicle.setStatus(status);
        vehicleRepository.save(vehicle);

        // Create traceability event
        createTraceabilityEvent(vehicle, Traceability.EventType.STATUS_CHANGE,
                "Status changed to " + status.name());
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

    private VehicleDTO mapToDTO(Vehicle vehicle) {
        return VehicleDTO.builder()
                .id(vehicle.getId())
                .brand(vehicle.getBrand())
                .model(vehicle.getModel())
                .year(vehicle.getYear())
                .vin(vehicle.getVin())
                .plate(vehicle.getPlate())
                .price(vehicle.getPrice())
                .color(vehicle.getColor())
                .kilometers(vehicle.getKilometers())
                .description(vehicle.getDescription())
                .status(vehicle.getStatus())
                .engine(vehicle.getEngine())
                .version(vehicle.getVersion())
                .transmission(vehicle.getTransmission())
                .sheetTechnicalData(vehicle.getSheetTechnicalData())
                .condition(vehicle.getCondition())
                .imageUrl(vehicle.getImageUrl())
                .thumbnailUrl(vehicle.getThumbnailUrl())
                .videoUrl(vehicle.getVideoUrl())
                .createdAt(vehicle.getCreatedAt())
                .updatedAt(vehicle.getUpdatedAt())
                .build();
    }
}
