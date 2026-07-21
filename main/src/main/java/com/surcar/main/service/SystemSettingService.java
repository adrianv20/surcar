package com.surcar.main.service;

import com.surcar.main.entity.SystemSetting;
import com.surcar.main.repository.SystemSettingRepository;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@AllArgsConstructor
public class SystemSettingService {

    private final SystemSettingRepository systemSettingRepository;

    @Transactional(readOnly = true)
    public String getSettingValue(String key, String defaultValue) {
        return systemSettingRepository.findByKey(key)
                .map(SystemSetting::getSettingValue)
                .orElse(defaultValue);
    }

    @Transactional(readOnly = true)
    public List<SystemSetting> getAllSettings() {
        return systemSettingRepository.findAll().stream()
                .filter(s -> !s.getDeleted())
                .toList();
    }

    @Transactional
    public SystemSetting saveSetting(String key, String value) {
        Optional<SystemSetting> existing = systemSettingRepository.findByKey(key);
        SystemSetting setting;
        if (existing.isPresent()) {
            setting = existing.get();
            setting.setSettingValue(value);
        } else {
            setting = SystemSetting.builder()
                    .settingKey(key)
                    .settingValue(value)
                    .build();
            setting.setDeleted(false);
        }
        return systemSettingRepository.save(setting);
    }
}
