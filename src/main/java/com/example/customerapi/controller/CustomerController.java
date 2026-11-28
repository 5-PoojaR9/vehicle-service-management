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
import java.util.Optional;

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
    public Customer getCustomerById(@PathVariable int id) {
        return customerService.getCustomerById(id);
    }

//    @PostMapping
//    public Customer addCustomer(@RequestBody Customer customer) {
//        return customerService.addCustomer(customer);
//    }
    
    @PostMapping("/addvehicles")
    public ResponseEntity<Vehicle> createVehicle(@RequestBody Vehicle vehicle) {
        Optional<Customer> customerOptional = customerRepository.findById(vehicle.getCustomer().getId());
        if (!customerOptional.isPresent()) {
            return ResponseEntity.badRequest().build();
        }

        Customer customer = customerOptional.get();
        vehicle.setCustomer(customer);
        Vehicle savedVehicle = vehicleRepository.save(vehicle);
        return ResponseEntity.ok(savedVehicle);
    }

    @PutMapping("/{id}")
    public Customer updateCustomer(@PathVariable int id, @RequestBody Customer customer) {
    	customer.setId(id);
    	return customerService.updateCustomer(customer);
    }

//    @DeleteMapping("/{id}")
//    public void deleteCustomer(@PathVariable int id) {
//        customerService.deleteCustomer(id);
//    }
}
