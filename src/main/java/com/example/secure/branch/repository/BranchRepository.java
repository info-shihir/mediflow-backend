package com.example.secure.branch.repository;

import com.example.secure.branch.entity.Branch;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface BranchRepository extends JpaRepository<Branch, Long> {

    boolean existsByNameIgnoreCaseAndEnabledTrue(String name);

    boolean existsByBranchCodeIgnoreCase(String branchCode);

    Optional<Branch> findByBranchCodeIgnoreCase(String branchCode);

    List<Branch> findByEnabledTrueOrderByNameAsc();
}
