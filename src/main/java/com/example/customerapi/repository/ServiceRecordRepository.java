package com.example.customerapi.repository;

import com.example.customerapi.model.ServiceRecord;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

public interface ServiceRecordRepository extends JpaRepository<ServiceRecord, Integer> {
	List<ServiceRecord> findByStatus(String status);

}
