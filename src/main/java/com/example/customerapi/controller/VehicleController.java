package com.example.customerapi.controller;

import com.example.customerapi.model.Customer;
import com.example.customerapi.model.Vehicle;
import com.example.customerapi.repository.CustomerRepository;
import com.example.customerapi.repository.VehicleRepository;
import com.example.customerapi.service.VehicleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/vehicles")
public class VehicleController {

    @Autowired
    private VehicleService vehicleService;
    @Autowired
    private VehicleRepository vehicleRepository;

    @Autowired
    private CustomerRepository customerRepository;

    @GetMapping
    public List<Vehicle> getAllVehicles() {
        return vehicleService.getAllVehicles();
    }

    @GetMapping("/{id}")
    public Vehicle getVehicleById(@PathVariable int id) {
        return vehicleService.getVehicleById(id);
    }

//    @PostMapping
//    public Vehicle addVehicle(@RequestBody Vehicle vehicle) {
//        return vehicleService.addVehicle(vehicle);
//    }

//        @PostMapping("/addvehicles")
//        public ResponseEntity<Vehicle> createVehicle(@RequestBody Vehicle vehicle) {
//            Optional<Customer> customerOptional = customerRepository.findById(vehicle.getCustomer().getId());
//            if (!customerOptional.isPresent()) {
//                return ResponseEntity.badRequest().build();
//            }
//
//            Customer customer = customerOptional.get();
//            vehicle.setCustomer(customer);
//            Vehicle savedVehicle = vehicleRepository.save(vehicle);
//            return ResponseEntity.ok(savedVehicle);
//        }
//
//    @PutMapping("/{id}")
//    public Vehicle updateVehicle(@RequestBody Vehicle vehicle) {
//        return vehicleService.updateVehicle(vehicle);
//    }
    @PutMapping("/{id}")
    public Vehicle updateVehicle(@PathVariable int id, @RequestBody Vehicle vehicle) {
        vehicle.setId(id); // Set the ID of the vehicle to be updated
        return vehicleService.updateVehicle(vehicle);
    }
//
//    @DeleteMapping("/{id}")
//    public void deleteVehicle(@PathVariable int id) {
//        vehicleService.deleteVehicle(id);
//    }
}
