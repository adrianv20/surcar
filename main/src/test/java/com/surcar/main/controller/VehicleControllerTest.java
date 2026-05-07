package com.surcar.main.controller;

import com.surcar.main.dto.VehicleDTO;
import com.surcar.main.service.VehicleService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class VehicleControllerTest {

    @Mock
    private VehicleService vehicleService;

    @InjectMocks
    private VehicleController vehicleController;

    private VehicleDTO vehicleDTO;
    private UUID vehicleId;

    @BeforeEach
    void setUp() {
        vehicleId = UUID.randomUUID();

        vehicleDTO = VehicleDTO.builder()
                .id(vehicleId)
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
        when(vehicleService.createVehicle(any(VehicleDTO.class)))
                .thenReturn(vehicleDTO);

        // Act
        ResponseEntity<VehicleDTO> response = vehicleController.createVehicle(vehicleDTO);

        // Assert
        assertNotNull(response);
        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("Toyota", response.getBody().getBrand());
        assertEquals("Camry", response.getBody().getModel());
    }

    @Test
    void testGetAllVehicles() {
        // Arrange
        Page<VehicleDTO> page = new PageImpl<>(List.of(vehicleDTO));
        when(vehicleService.getAllVehicles(any()))
                .thenReturn(page);

        // Act
        ResponseEntity<Page<VehicleDTO>> response = vehicleController.getAllVehicles(0, 10, "createdAt",
                Sort.Direction.ASC);

        // Assert
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(1, response.getBody().getContent().size());
    }

    @Test
    void testGetVehicleById() {
        // Arrange
        when(vehicleService.getVehicleById(vehicleId))
                .thenReturn(vehicleDTO);

        // Act
        ResponseEntity<VehicleDTO> response = vehicleController.getVehicleById(vehicleId);

        // Assert
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("Toyota", response.getBody().getBrand());
    }

    @Test
    void testUpdateVehicleSuccess() {
        // Arrange
        when(vehicleService.updateVehicle(any(UUID.class), any(VehicleDTO.class)))
                .thenReturn(vehicleDTO);

        // Act
        ResponseEntity<VehicleDTO> response = vehicleController.updateVehicle(vehicleId, vehicleDTO);

        // Assert
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("Toyota", response.getBody().getBrand());
    }

    @Test
    void testDeleteVehicleSuccess() {
        // Arrange
        doNothing().when(vehicleService).deleteVehicle(vehicleId);

        // Act
        ResponseEntity<Void> response = vehicleController.deleteVehicle(vehicleId);

        // Assert
        assertNotNull(response);
        assertEquals(HttpStatus.NO_CONTENT, response.getStatusCode());
    }
}
