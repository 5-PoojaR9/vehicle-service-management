package com.example.customerapi.controller;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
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
import com.example.customerapi.service.ServiceItemService;
import com.example.customerapi.service.ServiceRecordService;

import jakarta.servlet.http.HttpServletRequest;

@Controller
@RequestMapping("/advisor")
public class ServiceAdvisorController {

    @Autowired
    private ServiceRecordService serviceRecordService;

    @Autowired
    private ServiceItemService itemService;

    // Show scheduled records
    @GetMapping("/dashboard")
    public String viewScheduledRecords(Model model) {
        List<ServiceRecord> records = serviceRecordService.getAllRecords()
                .stream()
                .filter(record -> "Scheduled".equalsIgnoreCase(record.getStatus()))
                .collect(Collectors.toList());
        model.addAttribute("records", records);
        return "advisor_dashboard";
    }

    // Add items to record
    @GetMapping("/additems/{id}")
    public String showAddItemsForm(@PathVariable int id, Model model) {
        ServiceRecord record = serviceRecordService.getRecordById(id);
        List<ServiceItem> allItems = itemService.getAllItems();

        model.addAttribute("record", record);
        model.addAttribute("allItems", allItems);
        return "add_items";
    }
    
//    @GetMapping("/invoice/{recordId}")
//    public String printInvoice(@PathVariable int recordId, Model model, RedirectAttributes redirectAttributes) {
//    ServiceRecord record = serviceRecordService.getRecordById(recordId);
//
//if (record == null || !"Completed".equalsIgnoreCase(record.getStatus())) {
// redirectAttributes.addFlashAttribute("error", "Invoice available only for completed records.");
//    return "redirect:/advisor/dashboard";
//}
//
//   model.addAttribute("record", record);
// // model.addAttribute("customer", record.getCustomer());
//   model.addAttribute("vehicle", record.getVehicle());
//   // model.addAttribute("items", record.getServiceRecordItems()); // assuming mapped relationship
//   return "invoice"; // You'll create invoice.html
//    }
    
    @GetMapping("/invoice/{recordId}")
    public String printInvoice(@PathVariable int recordId, Model model, RedirectAttributes redirectAttributes) {
    ServiceRecord record = serviceRecordService.getRecordById(recordId);

     if (record == null || !"Completed".equalsIgnoreCase(record.getStatus())) {
     redirectAttributes.addFlashAttribute("error", "Invoice available only for completed records.");
     return "redirect:/advisor/dashboard";
    }

// Debug: Print items
    if (record.getServiceRecordItems() != null) {
    System.out.println("Items:");
    record.getServiceRecordItems().forEach(item ->
   System.out.println(item.getServiceItem().getItemName() + " - Qty: " + item.getQuantity()));
  } else {
  System.out.println("No service record items found.");
   }

   model.addAttribute("record", record);
   return "invoice";
    }


     //Submit completed service with selected items
//    @PostMapping("/complete")
//    public String completeService(@RequestParam int recordId,
//                                  @RequestParam List<Integer> itemIds,
// RedirectAttributes redirectAttributes) {
//
//        serviceRecordService.addItemsAndComplete(recordId, itemIds);
//        redirectAttributes.addFlashAttribute("success", "Service completed!");
//        return "redirect:/advisor/dashboard";
//    }
    
    
    @PostMapping("/complete")
    public String completeService(@RequestParam int recordId,
                                  @RequestParam List<Integer> itemIds,
                                  HttpServletRequest request,
                                  RedirectAttributes redirectAttributes) {

        Map<Integer, Integer> itemIdToQtyMap = new HashMap<>();

        for (Integer itemId : itemIds) {
            String qtyParam = "qty__" + itemId;
            String qtyValue = request.getParameter(qtyParam);
            int quantity = 1; // default
            try {
                quantity = Integer.parseInt(qtyValue);
            } catch (NumberFormatException e) {
                // handle invalid input gracefully, e.g., default remains 1
            }
            itemIdToQtyMap.put(itemId, quantity);
        }

        serviceRecordService.addItemsAndComplete(recordId, itemIdToQtyMap);
        redirectAttributes.addFlashAttribute("success", "Service completed!");
        return "redirect:/advisor/dashboard";
    }

}