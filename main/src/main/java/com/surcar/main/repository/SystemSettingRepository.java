package com.surcar.main.repository;

import com.surcar.main.entity.SystemSetting;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface SystemSettingRepository extends JpaRepository<SystemSetting, UUID> {

    @Query("SELECT s FROM SystemSetting s WHERE s.deleted = false AND s.settingKey = :key")
    Optional<SystemSetting> findByKey(@Param("key") String key);
}
