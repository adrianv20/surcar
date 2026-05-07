package com.surcar.main.service;

import com.surcar.main.dto.VehicleDTO;
import com.surcar.main.entity.Traceability;
import com.surcar.main.entity.Vehicle;
import com.surcar.main.exception.ResourceNotFoundException;
import com.surcar.main.exception.ValidationException;
import com.surcar.main.repository.TraceabilityRepository;
import com.surcar.main.repository.VehicleRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class VehicleServiceTest {

    @Mock
    private VehicleRepository vehicleRepository;

    @Mock
    private TraceabilityRepository traceabilityRepository;

    @InjectMocks
    private VehicleService vehicleService;

    private Vehicle testVehicle;
    private VehicleDTO vehicleDTO;
    private UUID vehicleId;

    @BeforeEach
    void setUp() {
        vehicleId = UUID.randomUUID();

        testVehicle = Vehicle.builder()
                .brand("Toyota")
                .model("Camry")
                .year(2022)
                .vin("12345678901234567")
                .plate("ABC1234")
                .price(BigDecimal.valueOf(25000))
                .color("Silver")
                .kilometers(50000L)
                .status(Vehicle.VehicleStatus.AVAILABLE)
                .description("Well maintained vehicle")
                .build();
        testVehicle.setId(vehicleId);
        testVehicle.setDeleted(false);

        vehicleDTO = VehicleDTO.builder()
                .brand("Toyota")
                .model("Camry")
                .year(2022)
                .vin("12345678901234567")
                .plate("ABC1234")
                .price(BigDecimal.valueOf(25000))
                .color("Silver")
                .kilometers(50000L)
                .description("Well maintained vehicle")
                .build();
    }

    @Test
    void testCreateVehicleSuccess() {
        // Arrange
        when(vehicleRepository.findByVin(anyString())).thenReturn(Optional.empty());
        when(vehicleRepository.findByPlate(anyString())).thenReturn(Optional.empty());
        when(vehicleRepository.save(any(Vehicle.class))).thenReturn(testVehicle);
        when(traceabilityRepository.save(any(Traceability.class))).thenReturn(null);

        // Act
        VehicleDTO result = vehicleService.createVehicle(vehicleDTO);

        // Assert
        assertNotNull(result);
        assertEquals("Toyota", result.getBrand());
        assertEquals("Camry", result.getModel());
        assertEquals(2022, result.getYear());

        verify(vehicleRepository, times(1)).findByVin(anyString());
        verify(vehicleRepository, times(1)).findByPlate(anyString());
        verify(vehicleRepository, times(1)).save(any(Vehicle.class));
        verify(traceabilityRepository, times(1)).save(any(Traceability.class));
    }

    @Test
    void testCreateVehicleVinAlreadyExists() {
        // Arrange
        when(vehicleRepository.findByVin("12345678901234567"))
                .thenReturn(Optional.of(testVehicle));

        // Act & Assert
        assertThrows(ValidationException.class, () -> vehicleService.createVehicle(vehicleDTO));

        verify(vehicleRepository, times(1)).findByVin(anyString());
        verify(vehicleRepository, never()).save(any(Vehicle.class));
    }

    @Test
    void testCreateVehiclePlateAlreadyExists() {
        // Arrange
        when(vehicleRepository.findByVin(anyString())).thenReturn(Optional.empty());
        when(vehicleRepository.findByPlate("ABC1234"))
                .thenReturn(Optional.of(testVehicle));

        // Act & Assert
        assertThrows(ValidationException.class, () -> vehicleService.createVehicle(vehicleDTO));

        verify(vehicleRepository, times(1)).findByVin(anyString());
        verify(vehicleRepository, times(1)).findByPlate(anyString());
        verify(vehicleRepository, never()).save(any(Vehicle.class));
    }

    @Test
    void testGetVehicleByIdSuccess() {
        // Arrange
        when(vehicleRepository.findById(vehicleId))
                .thenReturn(Optional.of(testVehicle));

        // Act
        VehicleDTO result = vehicleService.getVehicleById(vehicleId);

        // Assert
        assertNotNull(result);
        assertEquals("Toyota", result.getBrand());
        assertEquals(vehicleId, result.getId());

        verify(vehicleRepository, times(1)).findById(vehicleId);
    }

    @Test
    void testGetVehicleByIdNotFound() {
        // Arrange
        when(vehicleRepository.findById(vehicleId))
                .thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(ResourceNotFoundException.class, () -> vehicleService.getVehicleById(vehicleId));

        verify(vehicleRepository, times(1)).findById(vehicleId);
    }

    @Test
    void testUpdateVehicleSuccess() {
        // Arrange
        VehicleDTO updateDTO = VehicleDTO.builder()
                .brand("Honda")
                .model("Accord")
                .year(2023)
                .vin("12345678901234567")
                .plate("ABC1234")
                .price(BigDecimal.valueOf(27000))
                .color("Blue")
                .kilometers(30000L)
                .description("Updated vehicle")
                .build();

        when(vehicleRepository.findById(vehicleId))
                .thenReturn(Optional.of(testVehicle));
        when(vehicleRepository.save(any(Vehicle.class)))
                .thenReturn(testVehicle);
        when(traceabilityRepository.save(any(Traceability.class))).thenReturn(null);

        // Act
        VehicleDTO result = vehicleService.updateVehicle(vehicleId, updateDTO);

        // Assert
        assertNotNull(result);
        verify(vehicleRepository, times(1)).findById(vehicleId);
        verify(vehicleRepository, times(1)).save(any(Vehicle.class));
        verify(traceabilityRepository, times(1)).save(any(Traceability.class));
    }

    @Test
    void testDeleteVehicleSuccess() {
        // Arrange
        when(vehicleRepository.findById(vehicleId))
                .thenReturn(Optional.of(testVehicle));
        when(vehicleRepository.save(any(Vehicle.class)))
                .thenReturn(testVehicle);
        when(traceabilityRepository.save(any(Traceability.class))).thenReturn(null);

        // Act
        vehicleService.deleteVehicle(vehicleId);

        // Assert
        verify(vehicleRepository, times(1)).findById(vehicleId);
        verify(vehicleRepository, times(1)).save(any(Vehicle.class));
        verify(traceabilityRepository, times(1)).save(any(Traceability.class));
    }

    @Test
    void testGetAllVehicles() {
        // Arrange
        List<Vehicle> vehicles = List.of(testVehicle);
        Page<Vehicle> page = new PageImpl<>(vehicles);
        Pageable pageable = PageRequest.of(0, 10);
        when(vehicleRepository.findAllNotDeleted(pageable))
                .thenReturn(page);

        // Act
        Page<VehicleDTO> result = vehicleService.getAllVehicles(pageable);

        // Assert
        assertNotNull(result);
        assertEquals(1, result.getContent().size());

        verify(vehicleRepository, times(1)).findAllNotDeleted(pageable);
    }

    @Test
    void testGetVehiclesByStatus() {
        // Arrange
        List<Vehicle> vehicles = List.of(testVehicle);
        Page<Vehicle> page = new PageImpl<>(vehicles);
        Pageable pageable = PageRequest.of(0, 10);
        when(vehicleRepository.findByStatusAndNotDeleted(Vehicle.VehicleStatus.AVAILABLE, pageable))
                .thenReturn(page);

        // Act
        Page<VehicleDTO> result = vehicleService.getVehiclesByStatus(Vehicle.VehicleStatus.AVAILABLE, pageable);

        // Assert
        assertNotNull(result);
        assertEquals(1, result.getContent().size());

        verify(vehicleRepository, times(1)).findByStatusAndNotDeleted(Vehicle.VehicleStatus.AVAILABLE, pageable);
    }
}
