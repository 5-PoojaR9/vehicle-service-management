package com.example.customerapi.controller;

import com.example.customerapi.model.ServiceRecord;
import com.example.customerapi.service.ServiceRecordService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/** Admin pages that show service records. */
@Controller
@RequestMapping("/admin")
public class ServiceRecordController {

    @Autowired
    private ServiceRecordService serviceRecordService;

    @GetMapping("/servicerecord")
    public String listOfVehicles(Model model) {
        model.addAttribute("records", serviceRecordService.getAllRecords());
        return "scheduled_vehicles";
    }

    @GetMapping("/invoice/{id}")
    public String showInvoice(@PathVariable int id, Model model, RedirectAttributes redirectAttributes) {
        ServiceRecord record = serviceRecordService.getRecordById(id);
        if (record == null || ServiceRecordService.isOpen(record.getStatus())) {
            redirectAttributes.addFlashAttribute("error", "Invoice is only available for completed services.");
            return "redirect:/admin/completed";
        }
        model.addAttribute("record", record);
        model.addAttribute("grandTotal", record.getGrandTotal());
        return "invoice_template";
    }
}
