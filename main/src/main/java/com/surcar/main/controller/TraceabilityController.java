package com.surcar.main.controller;

import com.surcar.main.dto.TraceabilityDTO;
import com.surcar.main.entity.Traceability;
import com.surcar.main.service.TraceabilityService;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/traceability")
@AllArgsConstructor
public class TraceabilityController {

    private final TraceabilityService traceabilityService;

    @GetMapping
    @PreAuthorize("hasAnyRole('SELLER', 'MANAGER', 'ADMIN')")
    public ResponseEntity<Page<TraceabilityDTO>> getAllTraceability(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "eventDate") String sortBy,
            @RequestParam(defaultValue = "DESC") Sort.Direction direction,
            @RequestParam(required = false) Traceability.EventType eventType,
            @RequestParam(defaultValue = "") String search) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(direction, sortBy));
        Page<TraceabilityDTO> list = traceabilityService.getAllTraceability(pageable, eventType, search);
        return ResponseEntity.ok(list);
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('SELLER', 'MANAGER', 'ADMIN')")
    public ResponseEntity<TraceabilityDTO> createTraceabilityEvent(@Valid @RequestBody TraceabilityDTO dto) {
        TraceabilityDTO created = traceabilityService.createTraceabilityEvent(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('MANAGER', 'ADMIN')")
    public ResponseEntity<Void> deleteTraceability(@PathVariable UUID id) {
        traceabilityService.deleteTraceability(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/vehicle/{vehicleId}")
    @PreAuthorize("hasAnyRole('SELLER', 'MANAGER', 'ADMIN')")
    public ResponseEntity<List<TraceabilityDTO>> getVehicleTraceability(@PathVariable UUID vehicleId) {
        List<TraceabilityDTO> traceability = traceabilityService.getVehicleTraceability(vehicleId);
        return ResponseEntity.ok(traceability);
    }

    @GetMapping("/vehicle/{vehicleId}/paginated")
    @PreAuthorize("hasAnyRole('SELLER', 'MANAGER', 'ADMIN')")
    public ResponseEntity<Page<TraceabilityDTO>> getVehicleTraceabilityPaginated(
            @PathVariable UUID vehicleId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<TraceabilityDTO> traceability = traceabilityService.getVehicleTraceabilityPaginated(vehicleId, pageable);
        return ResponseEntity.ok(traceability);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('SELLER', 'MANAGER', 'ADMIN')")
    public ResponseEntity<TraceabilityDTO> getTraceabilityById(@PathVariable UUID id) {
        TraceabilityDTO traceability = traceabilityService.getTraceabilityById(id);
        return ResponseEntity.ok(traceability);
    }
}
