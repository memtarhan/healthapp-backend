package com.wellcalm.admin.service;

import com.wellcalm.admin.repository.SystemSettingsRepository;
import com.wellcalm.common.entity.SystemSettings;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class SettingsService {

    private final SystemSettingsRepository systemSettingsRepository;

    public Map<String, String> getAllSettings() {
        List<SystemSettings> settings = systemSettingsRepository.findAll();
        Map<String, String> result = new HashMap<>();
        for (SystemSettings setting : settings) {
            result.put(setting.getSettingKey(), setting.getSettingValue());
        }
        return result;
    }

    @Transactional
    public SystemSettings updateSetting(String key, String value) {
        SystemSettings setting = systemSettingsRepository.findBySettingKey(key)
                .orElseGet(() -> {
                    SystemSettings newSetting = new SystemSettings();
                    newSetting.setSettingKey(key);
                    return newSetting;
                });

        setting.setSettingValue(value);
        setting = systemSettingsRepository.save(setting);

        log.info("Updated system setting: {} = {}", key, value);

        return setting;
    }
}
