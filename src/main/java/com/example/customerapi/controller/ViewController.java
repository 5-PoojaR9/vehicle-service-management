package com.example.customerapi.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import com.example.customerapi.model.ServiceRecord;
import com.example.customerapi.repository.CustomerRepository;
import com.example.customerapi.repository.ServiceRecordRepository;
import com.example.customerapi.repository.VehicleRepository;

@Controller
public class ViewController {

    @Autowired
    private CustomerRepository customerRepository;

    @Autowired
    private VehicleRepository vehicleRepository;

    @Autowired
    private ServiceRecordRepository serviceRecordRepository;

    @GetMapping("/")
    public String home() {
        return "redirect:/index";
    }

    @GetMapping("/index")
    public String indexPage() {
        return "index";
    }

    @GetMapping("/admin/dashboard")
    public String adminDashboard(Model model) {
        // Numbers shown in the tiles at the top of the dashboard
        model.addAttribute("customerCount", customerRepository.count());
        model.addAttribute("vehicleCount", vehicleRepository.count());
        model.addAttribute("openCount", serviceRecordRepository.countByStatusIn(
                List.of(ServiceRecord.SCHEDULED, ServiceRecord.IN_PROGRESS)));
        model.addAttribute("awaitingPaymentCount", serviceRecordRepository.countByStatusIn(
                List.of(ServiceRecord.COMPLETED)));
        model.addAttribute("readyToDispatchCount", serviceRecordRepository.countByStatusIn(
                List.of(ServiceRecord.PAID)));
        return "admin_dashboard";
    }

    @GetMapping("/advisor/home")
    public String advisorHomePage() {
        return "redirect:/advisor/dashboard";
    }
}
