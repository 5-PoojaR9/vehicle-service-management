package com.example.customerapi.controller;

import com.example.customerapi.model.Customer;
import com.example.customerapi.model.Vehicle;
import com.example.customerapi.repository.CustomerRepository;
import com.example.customerapi.repository.VehicleRepository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;
import java.util.Optional;

@Controller
public class CustomerViewController {

@Autowired
private CustomerRepository customerRepository;

@Autowired
private VehicleRepository vehicleRepository;

@GetMapping("/customer/vehicles")
public String getCustomerVehicles(@RequestParam("id") int customerId, Model model) {
Optional<Customer> customerOptional = customerRepository.findById(customerId);

 if (customerOptional.isPresent()) {
 Customer customer = customerOptional.get();
  List<Vehicle> vehicles = vehicleRepository.findByCustomerId(customerId);

model.addAttribute("customer", customer);
model.addAttribute("vehicles", vehicles);
 return "vehicle_details"; // Thymeleaf page to display vehicle info
 } else {
  model.addAttribute("error", "Customer not found"); 
  return "vehicle_details";
}
}


@PostMapping("/customer/addvehicle")
public String addVehicleFromForm(@ModelAttribute Vehicle vehicle, Model model) {
if (vehicle.getCustomer() == null || vehicle.getCustomer().getId() == 0) {
 model.addAttribute("error", "Customer ID is required.");
 return "vehicle_details";
}

 Optional<Customer> customerOptional = customerRepository.findById(vehicle.getCustomer().getId());

 if (!customerOptional.isPresent()) {
 model.addAttribute("error", "Customer not found.");
 return "vehicle_details";
}

 vehicle.setCustomer(customerOptional.get());
 vehicleRepository.save(vehicle);

 model.addAttribute("success", "Vehicle added successfully.");
 model.addAttribute("customer", customerOptional.get());
 model.addAttribute("vehicles", vehicleRepository.findByCustomerId(customerOptional.get().getId()));

 return "vehicle_details";
}
//Show Add Vehicle Form
//@GetMapping("/customer/vehicles/add")
//public String showAddVehicleForm(@RequestParam("id") int customerId, Model model) {
//Optional<Customer> customerOptional = customerRepository.findById(customerId);
//
// if (customerOptional.isPresent()) {
// Vehicle vehicle = new Vehicle();
// vehicle.setCustomer(customerOptional.get());
//
// model.addAttribute("vehicle", vehicle);
// return "add_vehicle";
// } else {
// model.addAttribute("error", "Customer not found");
// return "vehicle_details";
//}
//}
//
////Save Vehicle
//@PostMapping("/customer/vehicles/save")
//public String saveVehicle(@ModelAttribute Vehicle vehicle) {
//vehicleRepository.save(vehicle);
//return "redirect:/customer/vehicles?id=" + vehicle.getCustomer().getId();
//}
}