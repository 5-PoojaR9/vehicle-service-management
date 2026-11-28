package com.example.customerapi.controller;

import com.example.customerapi.model.Customer;
import com.example.customerapi.model.Vehicle;
import com.example.customerapi.repository.CustomerRepository;
import com.example.customerapi.repository.VehicleRepository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/** Admin pages for customers and their vehicles. */
@Controller
public class CustomerViewController {

    @Autowired
    private CustomerRepository customerRepository;

    @Autowired
    private VehicleRepository vehicleRepository;

    @GetMapping("/view_details")
    public String viewDetailsPage(Model model) {
        model.addAttribute("customers", customerRepository.findAll());
        return "view_details";
    }

    @GetMapping("/customer/vehicles")
    public String getCustomerVehicles(@RequestParam(value = "id", required = false) Integer customerId,
                                      Model model, RedirectAttributes redirectAttributes) {
        Customer customer = customerId == null ? null : customerRepository.findById(customerId).orElse(null);
        if (customer == null) {
            redirectAttributes.addFlashAttribute("error", "Customer not found.");
            return "redirect:/view_details";
        }
        model.addAttribute("customer", customer);
        model.addAttribute("vehicles", vehicleRepository.findByCustomerId(customer.getId()));
        return "vehicle_details";
    }

    @PostMapping("/customer/add")
    public String addCustomer(@RequestParam String name, @RequestParam(required = false) String email,
                              RedirectAttributes redirectAttributes) {
        if (name == null || name.isBlank()) {
            redirectAttributes.addFlashAttribute("error", "Customer name is required.");
            return "redirect:/view_details";
        }
        Customer customer = new Customer();
        customer.setName(name.trim());
        customer.setEmail(email == null ? null : email.trim());
        customerRepository.save(customer);
        redirectAttributes.addFlashAttribute("success",
                "Customer added. Their Customer ID is " + customer.getId() + ".");
        return "redirect:/view_details";
    }

    @PostMapping("/customer/addvehicle")
    public String addVehicle(@RequestParam(required = false) Integer customerId,
                             @RequestParam String make, @RequestParam String model,
                             @RequestParam String registrationNumber,
                             RedirectAttributes redirectAttributes) {
        Customer customer = customerId == null ? null : customerRepository.findById(customerId).orElse(null);
        if (customer == null) {
            redirectAttributes.addFlashAttribute("error", "Customer not found. Check the Customer ID.");
            return "redirect:/view_details";
        }
        if (make.isBlank() || model.isBlank() || registrationNumber.isBlank()) {
            redirectAttributes.addFlashAttribute("error", "Make, model and registration number are all required.");
            return "redirect:/view_details";
        }
        Vehicle vehicle = new Vehicle();
        vehicle.setMake(make.trim());
        vehicle.setModel(model.trim());
        vehicle.setRegistrationNumber(registrationNumber.trim());
        vehicle.setCustomer(customer);
        vehicleRepository.save(vehicle);

        redirectAttributes.addFlashAttribute("success", "Vehicle added successfully.");
        return "redirect:/customer/vehicles?id=" + customer.getId();
    }

    @PostMapping("/customer/updatevehicle")
    public String updateVehicle(@RequestParam(required = false) Integer id,
                                @RequestParam String make, @RequestParam String model,
                                @RequestParam String registrationNumber,
                                RedirectAttributes redirectAttributes) {
        Vehicle vehicle = id == null ? null : vehicleRepository.findById(id).orElse(null);
        if (vehicle == null) {
            redirectAttributes.addFlashAttribute("error", "Vehicle not found. Check the Vehicle ID.");
            return "redirect:/view_details";
        }
        if (make.isBlank() || model.isBlank() || registrationNumber.isBlank()) {
            redirectAttributes.addFlashAttribute("error", "Make, model and registration number are all required.");
            return "redirect:/view_details";
        }
        // Only these fields change; the owner (customer) stays the same
        vehicle.setMake(make.trim());
        vehicle.setModel(model.trim());
        vehicle.setRegistrationNumber(registrationNumber.trim());
        vehicleRepository.save(vehicle);

        redirectAttributes.addFlashAttribute("success", "Vehicle updated successfully.");
        return "redirect:/customer/vehicles?id=" + vehicle.getCustomer().getId();
    }
}
