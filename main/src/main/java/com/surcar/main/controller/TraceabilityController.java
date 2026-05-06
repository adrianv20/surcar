package com.surcar.main.controller;

import com.surcar.main.dto.TraceabilityDTO;
import com.surcar.main.service.TraceabilityService;
import lombok.AllArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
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
