package com.example.customerapi.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.example.customerapi.model.ServiceItem;
import com.example.customerapi.model.ServiceRecord;
import com.example.customerapi.model.Vehicle;
import com.example.customerapi.service.ServiceItemService;
import com.example.customerapi.service.ServiceRecordService;
import com.example.customerapi.service.VehicleService;
@Controller
public class AdminController {

	@Autowired
    private VehicleService vehicleService;
    @Autowired
    private ServiceRecordService serviceRecordService;
    
    @GetMapping("/admin/updaterecord")
    public String showUpdateList(Model model) {
        List<ServiceRecord> records = serviceRecordService.getAllRecords();
        model.addAttribute("records", records);
        return "update_list";
    }

    // Show update form for specific record
    @GetMapping("/admin/updaterecord/{id}")
    public String showUpdateForm(@PathVariable int id, Model model) {
        ServiceRecord record = serviceRecordService.getRecordById(id);
        model.addAttribute("record", record);
        return "update_form";
   }

//    // Handle form submit
    @PostMapping("/admin/updaterecord")
    public String updateRecord(@ModelAttribute("records") ServiceRecord record, RedirectAttributes redirectAttributes) {
        serviceRecordService.updateRecord(record);
        redirectAttributes.addFlashAttribute("success", "Service record updated successfully!");
       return "redirect:/admin/updaterecord";
    }

        // Show all vehicles to schedule
        @GetMapping("/admin/schedule")
        public String showVehicleList(Model model) {
            model.addAttribute("vehicles", vehicleService.getAllVehicles());
            return "scheduled_vehicle_list";
        }

        // Show form to schedule a service
        @GetMapping("/admin/schedule/{id}")
        public String showScheduleForm(@PathVariable int id, Model model) {
        Vehicle vehicle = vehicleService.getVehicleById(id);
        ServiceRecord record = new ServiceRecord();
        record.setVehicle(vehicle); // Bind the vehicle to the record
        model.addAttribute("record", record);
        return "schedule_form";
        }
        
        @PostMapping("/admin/schedule")
        public String scheduleService(@ModelAttribute("record") ServiceRecord record,
                                      RedirectAttributes redirectAttributes) {

            // Fetch the full Vehicle object using the ID from the form
            int vehicleId = record.getVehicle().getId();  // hidden field in form
            Vehicle vehicle = vehicleService.getVehicleById(vehicleId);
            record.setVehicle(vehicle); // Attach the full vehicle object
            // Save the record
            serviceRecordService.addRecord(record);

            redirectAttributes.addFlashAttribute("success", "Service scheduled successfully!");
            return "redirect:/admin/schedule";
        }
        
//        @GetMapping("/admin/invoice/{id}")
//        public String generateInvoice(@PathVariable int id, Model model) {
//            ServiceRecord record = serviceRecordService.getRecordById(id);
//            model.addAttribute("record", record);
//            return "invoice_template"; // create this later if needed
//        }

        @GetMapping("/admin/payment/{id}")
        public String processPayment(@PathVariable int id, RedirectAttributes redirectAttributes) {
            ServiceRecord record = serviceRecordService.getRecordById(id);
            record.setStatus("Paid");
            serviceRecordService.updateRecord(record);
            redirectAttributes.addFlashAttribute("success", "Payment processed!");
            return "redirect:/admin/completed";
        }

        @GetMapping("/admin/dispatch/{id}")
        public String dispatchVehicle(@PathVariable int id, RedirectAttributes redirectAttributes) {
            ServiceRecord record = serviceRecordService.getRecordById(id);
            record.setStatus("Dispatched");
            serviceRecordService.updateRecord(record);
            redirectAttributes.addFlashAttribute("success", "Vehicle dispatched!");
            return "redirect:/admin/completed";
        }

        
        @GetMapping("/admin/completed")
        public String showCompletedRecords(Model model) {
            List<ServiceRecord> completedRecords = serviceRecordService.getRecordsByStatus("Completed");
            model.addAttribute("records", completedRecords);
            return "completed_services";
        }

    }