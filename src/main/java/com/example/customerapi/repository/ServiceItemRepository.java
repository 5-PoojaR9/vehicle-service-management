package com.example.customerapi.repository;

import com.example.customerapi.model.ServiceItem;

import org.springframework.data.jpa.repository.JpaRepository;

public interface ServiceItemRepository extends JpaRepository<ServiceItem, Integer> {
}
