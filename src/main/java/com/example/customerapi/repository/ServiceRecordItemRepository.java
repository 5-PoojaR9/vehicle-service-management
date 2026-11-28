package com.example.customerapi.repository;

import com.example.customerapi.model.ServiceRecordItem;
import com.example.customerapi.model.ServiceRecord;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ServiceRecordItemRepository extends JpaRepository<ServiceRecordItem, Integer> {
    List<ServiceRecordItem> findByServiceRecord(ServiceRecord record);
}