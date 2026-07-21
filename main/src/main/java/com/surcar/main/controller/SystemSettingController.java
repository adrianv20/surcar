package com.surcar.main.controller;

import com.surcar.main.entity.SystemSetting;
import com.surcar.main.service.SystemSettingService;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/settings")
@AllArgsConstructor
@PreAuthorize("hasAnyRole('MANAGER', 'ADMIN')")
public class SystemSettingController {

    private final SystemSettingService systemSettingService;

    @GetMapping
    public ResponseEntity<List<SystemSetting>> getAllSettings() {
        List<SystemSetting> settings = systemSettingService.getAllSettings();
        return ResponseEntity.ok(settings);
    }

    @PostMapping
    public ResponseEntity<SystemSetting> saveSetting(@RequestBody SettingRequest request) {
        SystemSetting setting = systemSettingService.saveSetting(request.getKey(), request.getValue());
        return ResponseEntity.ok(setting);
    }

    @PostMapping("/batch")
    public ResponseEntity<Void> saveSettings(@RequestBody List<SettingRequest> requests) {
        for (SettingRequest req : requests) {
            systemSettingService.saveSetting(req.getKey(), req.getValue());
        }
        return ResponseEntity.ok().build();
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class SettingRequest {
        private String key;
        private String value;
    }
}
