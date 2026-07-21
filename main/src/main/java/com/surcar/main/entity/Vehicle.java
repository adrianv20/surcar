package com.surcar.main.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "vehicles", indexes = {
        @Index(name = "idx_vin", columnList = "vin", unique = true),
        @Index(name = "idx_plate", columnList = "plate", unique = true),
        @Index(name = "idx_status", columnList = "status")
})
@Data
@EqualsAndHashCode(callSuper = false)
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Vehicle extends BaseEntity {

    @Column(name = "brand", nullable = false)
    private String brand;

    @Column(name = "model", nullable = false)
    private String model;

    @Column(name = "year", nullable = false)
    private Integer year;

    @Column(name = "vin", nullable = false, unique = true)
    private String vin;

    @Column(name = "plate", nullable = false, unique = true)
    private String plate;

    @Column(name = "price", nullable = false, precision = 10, scale = 2)
    private BigDecimal price;

    @Column(name = "color")
    private String color;

    @Column(name = "kilometers", nullable = false)
    @Builder.Default
    private Long kilometers = 0L;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    @Builder.Default
    private VehicleStatus status = VehicleStatus.AVAILABLE;

    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    @Column(name = "image_url")
    private String imageUrl;

    @ElementCollection
    @CollectionTable(name = "vehicle_images", joinColumns = @JoinColumn(name = "vehicle_id"))
    @Column(name = "image_url", nullable = false)
    @Builder.Default
    private List<String> imageUrls = new ArrayList<>();

    @Column(name = "thumbnail_url")
    private String thumbnailUrl;

    @Column(name = "video_url")
    private String videoUrl;

    @Column(name = "engine")
    private String engine;

    @Column(name = "version")
    private String version;

    @Column(name = "sheet_technical_data")
    private String sheetTechnicalData;

    @Column(name = "transmission")
    private String transmission;

    @Enumerated(EnumType.STRING)
    @Column(name = "condition", nullable = false)
    @Builder.Default
    private VehicleCondition condition = VehicleCondition.NEW;

    public enum VehicleCondition {
        NEW, SEMINEW, USED
    }

    public enum VehicleStatus {
        AVAILABLE, RESERVED, SOLD
    }
}
