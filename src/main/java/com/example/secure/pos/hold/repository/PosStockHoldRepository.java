package com.example.secure.pos.hold.repository;

import com.example.secure.pos.hold.entity.PosStockHold;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface PosStockHoldRepository extends JpaRepository<PosStockHold, Long> {

    List<PosStockHold> findByHoldToken(UUID holdToken);

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("delete from PosStockHold h where h.holdToken = :holdToken")
    void deleteByHoldToken(@Param("holdToken") UUID holdToken);

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("delete from PosStockHold h where h.expiresAt < :now")
    int deleteExpired(@Param("now") Instant now);

    @Query("""
        select h.batchId, coalesce(sum(h.qty), 0)
        from PosStockHold h
        where h.expiresAt > :now
          and h.enabled = true
          and (:excludeToken is null or h.holdToken <> :excludeToken)
        group by h.batchId
        """)
    List<Object[]> sumActiveQtyByBatchExcluding(
        @Param("now") Instant now,
        @Param("excludeToken") UUID excludeToken
    );
}
