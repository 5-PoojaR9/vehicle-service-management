package com.example.customerapi.repository;

import com.example.customerapi.model.Vehicle;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

public interface VehicleRepository extends JpaRepository<Vehicle, Integer> {
	List<Vehicle> findByCustomerId(int customerId);
}
