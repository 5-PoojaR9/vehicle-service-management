package com.example.customerapi.controller;

import java.io.IOException;

import com.example.customerapi.model.ServiceRecord;
import com.example.customerapi.service.InvoicePdfService;
import com.example.customerapi.service.ServiceRecordService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import jakarta.servlet.http.HttpServletResponse;

/** Admin pages that show service records. */
@Controller
@RequestMapping("/admin")
public class ServiceRecordController {

    @Autowired
    private ServiceRecordService serviceRecordService;

    @Autowired
    private InvoicePdfService invoicePdfService;

    @GetMapping("/servicerecord")
    public String listOfVehicles(Model model) {
        model.addAttribute("records", serviceRecordService.getAllRecords());
        return "scheduled_vehicles";
    }

    /** Downloads the invoice as a PDF file. */
    @GetMapping("/invoice/{id}")
    public String downloadInvoice(@PathVariable int id, HttpServletResponse response,
                                  RedirectAttributes redirectAttributes) throws IOException {
        ServiceRecord record = serviceRecordService.getRecordById(id);
        if (record == null || ServiceRecordService.isOpen(record.getStatus())) {
            redirectAttributes.addFlashAttribute("error", "Invoice is only available for completed services.");
            return "redirect:/admin/completed";
        }
        invoicePdfService.sendAsDownload(record, response);
        return null; // response already written
    }
}
