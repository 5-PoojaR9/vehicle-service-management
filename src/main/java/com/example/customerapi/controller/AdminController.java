package com.example.customerapi.controller;

import java.time.LocalDate;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.example.customerapi.model.ServiceItem;
import com.example.customerapi.model.ServiceRecord;
import com.example.customerapi.model.Vehicle;
import com.example.customerapi.service.ServiceItemService;
import com.example.customerapi.service.ServiceRecordService;
import com.example.customerapi.service.VehicleService;

@Controller
@RequestMapping("/admin")
public class AdminController {

    @Autowired
    private VehicleService vehicleService;

    @Autowired
    private ServiceRecordService serviceRecordService;

    @Autowired
    private ServiceItemService itemService;

    // ---------- Update records ----------

    @GetMapping("/updaterecord")
    public String showUpdateList(Model model) {
        model.addAttribute("records", serviceRecordService.getAllRecords());
        return "update_list";
    }

    @GetMapping("/updaterecord/{id}")
    public String showUpdateForm(@PathVariable int id, Model model, RedirectAttributes redirectAttributes) {
        ServiceRecord record = serviceRecordService.getRecordById(id);
        if (record == null) {
            redirectAttributes.addFlashAttribute("error", "Service record not found.");
            return "redirect:/admin/updaterecord";
        }
        if (!ServiceRecordService.isOpen(record.getStatus())) {
            redirectAttributes.addFlashAttribute("error",
                    "Record " + id + " is " + record.getStatus() + " and can no longer be edited.");
            return "redirect:/admin/updaterecord";
        }
        model.addAttribute("record", record);
        return "update_form";
    }

    @PostMapping("/updaterecord")
    public String updateRecord(@RequestParam int id,
                               @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate serviceDate,
                               @RequestParam String status,
                               RedirectAttributes redirectAttributes) {
        String error = serviceRecordService.updateDateAndStatus(id, serviceDate, status);
        if (error != null) {
            redirectAttributes.addFlashAttribute("error", error);
        } else {
            redirectAttributes.addFlashAttribute("success", "Service record updated successfully!");
        }
        return "redirect:/admin/updaterecord";
    }

    // ---------- Schedule services ----------

    @GetMapping("/schedule")
    public String showVehicleList(Model model) {
        model.addAttribute("vehicles", vehicleService.getAllVehicles());
        model.addAttribute("latestRecords", serviceRecordService.getLatestRecordPerVehicle());
        return "scheduled_vehicle_list";
    }

    @GetMapping("/schedule/{id}")
    public String showScheduleForm(@PathVariable int id, Model model, RedirectAttributes redirectAttributes) {
        Vehicle vehicle = vehicleService.getVehicleById(id);
        if (vehicle == null) {
            redirectAttributes.addFlashAttribute("error", "Vehicle not found.");
            return "redirect:/admin/schedule";
        }
        model.addAttribute("vehicle", vehicle);
        return "schedule_form";
    }

    @PostMapping("/schedule")
    public String scheduleService(@RequestParam int vehicleId,
                                  @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate serviceDate,
                                  @RequestParam(defaultValue = ServiceRecord.SCHEDULED) String status,
                                  RedirectAttributes redirectAttributes) {
        String error = serviceRecordService.schedule(vehicleId, serviceDate, status);
        if (error != null) {
            redirectAttributes.addFlashAttribute("error", error);
        } else {
            redirectAttributes.addFlashAttribute("success", "Service scheduled successfully!");
        }
        return "redirect:/admin/schedule";
    }

    // ---------- Completed services: payment and dispatch ----------

    @GetMapping("/completed")
    public String showCompletedRecords(Model model) {
        model.addAttribute("records", serviceRecordService.getRecordsByStatus(
                ServiceRecord.COMPLETED, ServiceRecord.PAID, ServiceRecord.DISPATCHED));
        return "completed_services";
    }

    @PostMapping("/payment/{id}")
    public String processPayment(@PathVariable int id, RedirectAttributes redirectAttributes) {
        String error = serviceRecordService.markPaid(id);
        redirectAttributes.addFlashAttribute(error != null ? "error" : "success",
                error != null ? error : "Payment processed!");
        return "redirect:/admin/completed";
    }

    @PostMapping("/dispatch/{id}")
    public String dispatchVehicle(@PathVariable int id, RedirectAttributes redirectAttributes) {
        String error = serviceRecordService.markDispatched(id);
        redirectAttributes.addFlashAttribute(error != null ? "error" : "success",
                error != null ? error : "Vehicle dispatched!");
        return "redirect:/admin/completed";
    }

    // ---------- Service items (parts and labour the advisor can add) ----------

    @GetMapping("/items")
    public String showItems(Model model) {
        model.addAttribute("items", itemService.getAllItems());
        return "service_items";
    }

    @PostMapping("/items")
    public String addItem(@RequestParam String itemName, @RequestParam(required = false) Double price,
                          RedirectAttributes redirectAttributes) {
        if (itemName == null || itemName.isBlank()) {
            redirectAttributes.addFlashAttribute("error", "Item name is required.");
        } else if (price == null || price < 0) {
            redirectAttributes.addFlashAttribute("error", "Price must be 0 or more.");
        } else {
            ServiceItem item = new ServiceItem();
            item.setItemName(itemName.trim());
            item.setPrice(price);
            itemService.addItem(item);
            redirectAttributes.addFlashAttribute("success", "Item added.");
        }
        return "redirect:/admin/items";
    }
}
