package com.example.secure.returns.repository;

import com.example.secure.returns.entity.ReturnRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;
import org.springframework.stereotype.Repository;

@Repository
public interface ReturnRecordRepository extends JpaRepository<ReturnRecord, String>, QuerydslPredicateExecutor<ReturnRecord> {
}