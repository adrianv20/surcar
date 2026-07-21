package com.surcar.main.service;

import com.surcar.main.dto.VehicleDTO;
import com.surcar.main.entity.Traceability;
import com.surcar.main.entity.User;
import com.surcar.main.entity.Vehicle;
import com.surcar.main.exception.ResourceNotFoundException;
import com.surcar.main.exception.ValidationException;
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
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
@AllArgsConstructor
public class VehicleService {

    private final VehicleRepository vehicleRepository;
    private final TraceabilityRepository traceabilityRepository;
    private final CloudinaryService cloudinaryService;
    private final UserRepository userRepository;

    @Transactional
    public VehicleDTO createVehicle(VehicleDTO vehicleDTO) {
        // Validate VIN and Plate are unique
        if (vehicleRepository.findByVin(vehicleDTO.getVin()).isPresent()) {
            throw new ValidationException("Vehicle with this VIN already exists");
        }
        if (vehicleRepository.findByPlate(vehicleDTO.getPlate()).isPresent()) {
            throw new ValidationException("Vehicle with this plate already exists");
        }

        List<String> imageUrls = vehicleDTO.getImageUrls() == null
                ? new ArrayList<>()
                : new ArrayList<>(vehicleDTO.getImageUrls());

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
                .imageUrls(imageUrls)
                .thumbnailUrl(vehicleDTO.getThumbnailUrl())
                .videoUrl(vehicleDTO.getVideoUrl())
                .build();
        vehicle.setDeleted(false);

        Vehicle savedVehicle = vehicleRepository.save(vehicle);

        // Create traceability event
        String brandModel = savedVehicle.getBrand() + " " + savedVehicle.getModel();
        String desc = String.format("Vehículo registrado: %s (%d) - Placa: %s, VIN: %s, Condición: %s, Precio: %,.2f COP",
                brandModel, savedVehicle.getYear(), savedVehicle.getPlate(), savedVehicle.getVin(),
                savedVehicle.getCondition() != null ? savedVehicle.getCondition().name() : "N/A", savedVehicle.getPrice());
        createTraceabilityEvent(savedVehicle, Traceability.EventType.CREATED, desc);

        return mapToDTO(savedVehicle);
    }

    @Transactional(readOnly = true)
    public Page<VehicleDTO> getAllVehicles(Pageable pageable, String search) {
        return vehicleRepository.findAllNotDeleted(pageable, search)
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

        // Track changes for traceability
        List<String> changes = new ArrayList<>();
        if (vehicle.getPrice() == null && vehicleDTO.getPrice() != null) {
            changes.add(String.format("Precio establecido a %,.2f COP", vehicleDTO.getPrice()));
        } else if (vehicle.getPrice() != null && !vehicle.getPrice().equals(vehicleDTO.getPrice())) {
            changes.add(String.format("Precio cambiado de %,.2f COP a %,.2f COP", vehicle.getPrice(), vehicleDTO.getPrice()));
        }

        if (vehicle.getColor() == null && vehicleDTO.getColor() != null) {
            changes.add("Color establecido a '" + vehicleDTO.getColor() + "'");
        } else if (vehicle.getColor() != null && !vehicle.getColor().equalsIgnoreCase(vehicleDTO.getColor())) {
            changes.add("Color cambiado de '" + vehicle.getColor() + "' a '" + vehicleDTO.getColor() + "'");
        }

        if (vehicle.getKilometers() == null && vehicleDTO.getKilometers() != null) {
            changes.add(String.format("Kilómetros establecidos a %,d km", vehicleDTO.getKilometers()));
        } else if (vehicle.getKilometers() != null && !vehicle.getKilometers().equals(vehicleDTO.getKilometers())) {
            changes.add(String.format("Kilómetros cambiados de %,d km a %,d km", vehicle.getKilometers(), vehicleDTO.getKilometers()));
        }

        if (vehicle.getCondition() == null && vehicleDTO.getCondition() != null) {
            changes.add("Condición establecida a " + vehicleDTO.getCondition().name());
        } else if (vehicle.getCondition() != null && vehicle.getCondition() != vehicleDTO.getCondition()) {
            changes.add("Condición cambiada de " + vehicle.getCondition().name() + " a " + vehicleDTO.getCondition().name());
        }

        if (vehicle.getYear() != vehicleDTO.getYear()) {
            changes.add(String.format("Año cambiado de %d a %d", vehicle.getYear(), vehicleDTO.getYear()));
        }

        if (vehicle.getBrand() != null && (!vehicle.getBrand().equals(vehicleDTO.getBrand()) || !vehicle.getModel().equals(vehicleDTO.getModel()))) {
            changes.add("Modelo cambiado de " + vehicle.getBrand() + " " + vehicle.getModel() + " a " + vehicleDTO.getBrand() + " " + vehicleDTO.getModel());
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
        if (vehicleDTO.getImageUrls() != null) {
            vehicle.setImageUrls(new ArrayList<>(vehicleDTO.getImageUrls()));
        }
        vehicle.setThumbnailUrl(vehicleDTO.getThumbnailUrl());
        vehicle.setVideoUrl(vehicleDTO.getVideoUrl());

        Vehicle updatedVehicle = vehicleRepository.save(vehicle);

        // Create traceability event
        String desc = "Vehículo actualizado.";
        if (!changes.isEmpty()) {
            desc += " Cambios: " + String.join(", ", changes);
        } else {
            desc += " Sin cambios en los campos principales.";
        }

        Traceability.EventType eventType = Traceability.EventType.STATUS_CHANGE;
        if (changes.size() == 1 && changes.get(0).startsWith("Precio")) {
            eventType = Traceability.EventType.PRICE_CHANGE;
        } else if (changes.isEmpty()) {
            eventType = Traceability.EventType.OTHER;
        }

        createTraceabilityEvent(updatedVehicle, eventType, desc);

        return mapToDTO(updatedVehicle);
    }

    @Transactional
    public void deleteVehicle(UUID id) {
        Vehicle vehicle = vehicleRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Vehicle not found with id: " + id));

        // Delete images from Cloudinary
        if (vehicle.getImageUrls() != null) {
            for (String url : vehicle.getImageUrls()) {
                cloudinaryService.deleteImage(url);
            }
        }
        if (vehicle.getImageUrl() != null) {
            cloudinaryService.deleteImage(vehicle.getImageUrl());
        }

        vehicle.setDeleted(true);
        vehicleRepository.save(vehicle);

        // Create traceability event
        String brandModel = vehicle.getBrand() + " " + vehicle.getModel();
        String desc = String.format("Vehículo eliminado (soft delete): %s - Placa: %s, VIN: %s",
                brandModel, vehicle.getPlate(), vehicle.getVin());
        createTraceabilityEvent(vehicle, Traceability.EventType.OTHER, desc);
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

    private User getCurrentUser() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.isAuthenticated() && !(auth instanceof AnonymousAuthenticationToken)) {
            String email = auth.getName();
            return userRepository.findByEmail(email).orElse(null);
        }
        return null;
    }

    private void createTraceabilityEvent(Vehicle vehicle, Traceability.EventType eventType, String description) {
        User currentUser = getCurrentUser();
        Traceability traceability = Traceability.builder()
                .vehicle(vehicle)
                .eventType(eventType)
                .description(description)
                .eventDate(LocalDateTime.now())
                .user(currentUser)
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
                .imageUrls(vehicle.getImageUrls())
                .thumbnailUrl(vehicle.getThumbnailUrl())
                .videoUrl(vehicle.getVideoUrl())
                .createdAt(vehicle.getCreatedAt())
                .updatedAt(vehicle.getUpdatedAt())
                .build();
    }

    @Transactional
    public VehicleDTO addVehicleImages(UUID id, List<String> imageUrls) {
        Vehicle vehicle = vehicleRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Vehicle not found with id: " + id));

        if (vehicle.getDeleted()) {
            throw new ResourceNotFoundException("Vehicle not found with id: " + id);
        }

        if (imageUrls == null || imageUrls.isEmpty()) {
            throw new ValidationException("No images were provided");
        }

        if (vehicle.getImageUrls() == null) {
            vehicle.setImageUrls(new ArrayList<>());
        }

        vehicle.getImageUrls().addAll(imageUrls);
        if (vehicle.getImageUrl() == null) {
            vehicle.setImageUrl(imageUrls.get(0));
        }

        Vehicle updatedVehicle = vehicleRepository.save(vehicle);
        createTraceabilityEvent(updatedVehicle, Traceability.EventType.STATUS_CHANGE, "Vehicle images updated");

        return mapToDTO(updatedVehicle);
    }
}
