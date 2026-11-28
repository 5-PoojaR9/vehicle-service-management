package com.example.customerapi.repository;

import com.example.customerapi.model.ServiceItem;
import com.example.customerapi.model.ServiceRecordItem;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

public interface ServiceItemRepository extends JpaRepository<ServiceItem, Integer> {

}
