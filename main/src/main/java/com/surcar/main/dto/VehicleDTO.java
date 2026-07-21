package com.surcar.main.dto;

import com.surcar.main.entity.Vehicle;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class VehicleDTO {

    private UUID id;

    @NotBlank(message = "Brand is required")
    @Size(min = 2, max = 50, message = "Brand must be between 2 and 50 characters")
    private String brand;

    @NotBlank(message = "Model is required")
    @Size(min = 1, max = 50, message = "Model must be between 1 and 50 characters")
    private String model;

    @NotNull(message = "Year is required")
    @Min(value = 1900, message = "Year must be valid")
    @Max(value = 2100, message = "Year must be valid")
    private Integer year;

    @NotBlank(message = "VIN is required")
    @Size(min = 17, max = 17, message = "VIN must be 17 characters")
    private String vin;

    @NotBlank(message = "Plate is required")
    @Pattern(regexp = "^[A-Z0-9]{6,8}$", message = "Plate must be 6-8 alphanumeric characters")
    private String plate;

    @NotNull(message = "Price is required")
    @DecimalMin(value = "0.0", inclusive = false, message = "Price must be greater than 0")
    private BigDecimal price;

    @NotBlank(message = "Color is required")
    @Size(max = 50, message = "Color must not exceed 50 characters")
    private String color;

    @NotNull(message = "Kilometers is required")
    @Min(value = 0, message = "Kilometers cannot be negative")
    private Long kilometers;

    private String description;

    private Vehicle.VehicleStatus status;

    private String imageUrl;

    private List<String> imageUrls;

    private String thumbnailUrl;

    private String videoUrl;

    @NotNull(message = "Engine is required")
    private String engine;
    @NotNull(message = "Version is required")
    private String version;
    @NotNull(message = "Transmission is required")
    private String transmission;
    @NotNull(message = "Technical Data is required")
    private String sheetTechnicalData;

    private Vehicle.VehicleCondition condition;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
