package com.example.customerapi.controller;

import com.example.customerapi.model.Customer;
import com.example.customerapi.model.Vehicle;
import com.example.customerapi.repository.CustomerRepository;
import com.example.customerapi.service.VehicleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/** JSON API for vehicles (admin login required). */
@RestController
@RequestMapping("/api/vehicles")
public class VehicleController {

    @Autowired
    private VehicleService vehicleService;

    @Autowired
    private CustomerRepository customerRepository;

    @GetMapping
    public List<Vehicle> getAllVehicles() {
        return vehicleService.getAllVehicles();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Vehicle> getVehicleById(@PathVariable int id) {
        Vehicle vehicle = vehicleService.getVehicleById(id);
        return vehicle == null ? ResponseEntity.notFound().build() : ResponseEntity.ok(vehicle);
    }

    /** Only the fields you send are changed; the owner stays the same unless a new customer id is sent. */
    @PutMapping("/{id}")
    public ResponseEntity<Vehicle> updateVehicle(@PathVariable int id, @RequestBody Vehicle changes) {
        Vehicle existing = vehicleService.getVehicleById(id);
        if (existing == null) {
            return ResponseEntity.notFound().build();
        }
        if (changes.getMake() != null) existing.setMake(changes.getMake());
        if (changes.getModel() != null) existing.setModel(changes.getModel());
        if (changes.getRegistrationNumber() != null) existing.setRegistrationNumber(changes.getRegistrationNumber());
        if (changes.getCustomer() != null) {
            Customer customer = customerRepository.findById(changes.getCustomer().getId()).orElse(null);
            if (customer == null) {
                return ResponseEntity.badRequest().build();
            }
            existing.setCustomer(customer);
        }
        return ResponseEntity.ok(vehicleService.updateVehicle(existing));
    }
}
