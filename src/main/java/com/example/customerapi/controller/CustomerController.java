package com.example.customerapi.controller;

import com.example.customerapi.model.Customer;
import com.example.customerapi.model.Vehicle;
import com.example.customerapi.repository.CustomerRepository;
import com.example.customerapi.repository.VehicleRepository;
import com.example.customerapi.service.CustomerService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/** JSON API for customers (admin login required). */
@RestController
@RequestMapping("/api/customers")
public class CustomerController {

    @Autowired
    private CustomerService customerService;

    @Autowired
    private CustomerRepository customerRepository;

    @Autowired
    private VehicleRepository vehicleRepository;

    @GetMapping
    public List<Customer> getAllCustomers() {
        return customerService.getAllCustomers();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Customer> getCustomerById(@PathVariable int id) {
        Customer customer = customerService.getCustomerById(id);
        return customer == null ? ResponseEntity.notFound().build() : ResponseEntity.ok(customer);
    }

    @PostMapping
    public ResponseEntity<Customer> addCustomer(@RequestBody Customer customer) {
        if (customer.getName() == null || customer.getName().isBlank()) {
            return ResponseEntity.badRequest().build();
        }
        customer.setId(0);
        return ResponseEntity.ok(customerService.addCustomer(customer));
    }

    @PostMapping("/addvehicles")
    public ResponseEntity<Vehicle> createVehicle(@RequestBody Vehicle vehicle) {
        if (vehicle.getCustomer() == null) {
            return ResponseEntity.badRequest().build();
        }
        Customer customer = customerRepository.findById(vehicle.getCustomer().getId()).orElse(null);
        if (customer == null) {
            return ResponseEntity.badRequest().build();
        }
        vehicle.setId(0);
        vehicle.setCustomer(customer);
        return ResponseEntity.ok(vehicleRepository.save(vehicle));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Customer> updateCustomer(@PathVariable int id, @RequestBody Customer changes) {
        Customer existing = customerService.getCustomerById(id);
        if (existing == null) {
            return ResponseEntity.notFound().build();
        }
        if (changes.getName() != null) existing.setName(changes.getName());
        if (changes.getEmail() != null) existing.setEmail(changes.getEmail());
        return ResponseEntity.ok(customerService.updateCustomer(existing));
    }
}
