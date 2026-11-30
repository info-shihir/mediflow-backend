package com.example.secure.common.sequence;

import jakarta.persistence.LockModeType;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface PharmacySequenceRepository extends JpaRepository<PharmacySequence, String> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT s FROM PharmacySequence s WHERE s.name = :name")
    Optional<PharmacySequence> findForUpdate(@Param("name") String name);
}
