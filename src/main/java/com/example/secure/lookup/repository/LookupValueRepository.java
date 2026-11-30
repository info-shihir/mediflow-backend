package com.example.secure.lookup.repository;

import com.example.secure.lookup.LookupType;
import com.example.secure.lookup.entity.LookupValue;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface LookupValueRepository extends JpaRepository<LookupValue, Long> {

    List<LookupValue> findByEnabledTrueOrderByLookupTypeAscSortOrderAscValueAsc();

    List<LookupValue> findByLookupTypeAndEnabledTrueOrderBySortOrderAscValueAsc(LookupType lookupType);

    boolean existsByLookupTypeAndValueIgnoreCaseAndEnabledTrue(LookupType lookupType, String value);

    Optional<LookupValue> findByLookupTypeAndValueIgnoreCase(LookupType lookupType, String value);

    Optional<LookupValue> findTopByLookupTypeOrderBySortOrderDesc(LookupType lookupType);
}
