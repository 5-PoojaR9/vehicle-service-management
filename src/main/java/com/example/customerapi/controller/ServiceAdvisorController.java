package com.example.customerapi.controller;

import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.example.customerapi.model.ServiceRecord;
import com.example.customerapi.service.InvoicePdfService;
import com.example.customerapi.service.ServiceItemService;
import com.example.customerapi.service.ServiceRecordService;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Controller
@RequestMapping("/advisor")
public class ServiceAdvisorController {

    @Autowired
    private ServiceRecordService serviceRecordService;

    @Autowired
    private ServiceItemService itemService;

    @Autowired
    private InvoicePdfService invoicePdfService;

    /** My Jobs: services waiting for the advisor to work on. */
    @GetMapping("/dashboard")
    public String viewScheduledRecords(Model model) {
        model.addAttribute("records", serviceRecordService.getRecordsByStatus(
                ServiceRecord.SCHEDULED, ServiceRecord.IN_PROGRESS));
        model.addAttribute("completedCount", serviceRecordService.getRecordsByStatus(
                ServiceRecord.COMPLETED, ServiceRecord.PAID, ServiceRecord.DISPATCHED).size());
        return "advisor_dashboard";
    }

    /** Invoices: finished services, each with a PDF invoice to download. */
    @GetMapping("/invoices")
    public String viewInvoices(Model model) {
        model.addAttribute("completedRecords", serviceRecordService.getRecordsByStatus(
                ServiceRecord.COMPLETED, ServiceRecord.PAID, ServiceRecord.DISPATCHED));
        return "advisor_invoices";
    }

    @GetMapping("/additems/{id}")
    public String showAddItemsForm(@PathVariable int id, Model model, RedirectAttributes redirectAttributes) {
        ServiceRecord record = serviceRecordService.getRecordById(id);
        if (record == null || !ServiceRecordService.isOpen(record.getStatus())) {
            redirectAttributes.addFlashAttribute("error", "This service record is not open for work.");
            return "redirect:/advisor/dashboard";
        }
        model.addAttribute("record", record);
        model.addAttribute("allItems", itemService.getAllItems());
        return "add_items";
    }

    /** Downloads the invoice as a PDF file. */
    @GetMapping("/invoice/{recordId}")
    public String downloadInvoice(@PathVariable int recordId, HttpServletResponse response,
                                  RedirectAttributes redirectAttributes) throws IOException {
        ServiceRecord record = serviceRecordService.getRecordById(recordId);
        if (record == null || ServiceRecordService.isOpen(record.getStatus())) {
            redirectAttributes.addFlashAttribute("error", "Invoice available only for completed records.");
            return "redirect:/advisor/invoices";
        }
        invoicePdfService.sendAsDownload(record, response);
        return null; // response already written
    }

    @PostMapping("/complete")
    public String completeService(@RequestParam int recordId,
                                  @RequestParam(required = false) List<Integer> itemIds,
                                  HttpServletRequest request,
                                  RedirectAttributes redirectAttributes) {
        if (itemIds == null || itemIds.isEmpty()) {
            redirectAttributes.addFlashAttribute("error", "Please select at least one item.");
            return "redirect:/advisor/additems/" + recordId;
        }

        Map<Integer, Integer> itemIdToQtyMap = new LinkedHashMap<>();
        for (Integer itemId : itemIds) {
            int quantity = 1;
            try {
                quantity = Math.max(1, Integer.parseInt(request.getParameter("qty__" + itemId)));
            } catch (NumberFormatException e) {
                // missing or invalid number: keep 1
            }
            itemIdToQtyMap.put(itemId, quantity);
        }

        String error = serviceRecordService.addItemsAndComplete(recordId, itemIdToQtyMap);
        if (error != null) {
            redirectAttributes.addFlashAttribute("error", error);
            return "redirect:/advisor/dashboard";
        }
        redirectAttributes.addFlashAttribute("success", "Service completed!");
        return "redirect:/advisor/dashboard";
    }
}
