package com.example.secure.pharmacysetting.repository;

import com.example.secure.pharmacysetting.entity.PharmacySetting;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface PharmacySettingRepository extends JpaRepository<PharmacySetting, Long> {

    Optional<PharmacySetting> findFirstByEnabledTrueOrderByIdAsc();
}
