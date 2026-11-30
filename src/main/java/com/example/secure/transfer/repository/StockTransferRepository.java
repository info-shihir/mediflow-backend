package com.example.secure.transfer.repository;

import com.example.secure.transfer.entity.StockTransfer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;
import org.springframework.stereotype.Repository;

@Repository
public interface StockTransferRepository extends JpaRepository<StockTransfer, String>, QuerydslPredicateExecutor<StockTransfer> {
}