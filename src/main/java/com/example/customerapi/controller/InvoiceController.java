//package com.example.customerapi.controller;
//
//import java.util.ArrayList;
//import java.util.List;
//import java.util.Map;
//
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.stereotype.Controller;
//import org.springframework.web.bind.annotation.PostMapping;
//import org.springframework.web.bind.annotation.RequestParam;
//import org.springframework.web.servlet.mvc.support.RedirectAttributes;
//
//import com.example.customerapi.model.ServiceItem;
//import com.example.customerapi.model.ServiceRecord;
//import com.example.customerapi.model.ServiceRecordItem;
//import com.example.customerapi.repository.ServiceRecordItemRepository;
//import com.example.customerapi.service.ServiceItemService;
//import com.example.customerapi.service.ServiceRecordItemService;
//import com.example.customerapi.service.ServiceRecordService;
//
//import jakarta.servlet.http.HttpServletRequest;
//@Controller
//public class InvoiceController {
//
//	@Autowired
//    private ServiceRecordItemService recordItemService;
//	
//	@Autowired
//    private ServiceItemService itemService;
//	
//	@Autowired
//	private ServiceRecordService serviceRecordService;
//
//	@Autowired
//	private ServiceItemService serviceItemService;
//
//	@Autowired
//	private ServiceRecordItemRepository serviceRecordItemRepository;
//	
//	@PostMapping("/advisor/complete")
//	public String completeService(
//	        @RequestParam("recordId") int recordId,
//	        @RequestParam(value = "itemIds", required = false) List<Integer> itemIds,
//	        HttpServletRequest request,
//	        RedirectAttributes redirectAttributes
//	) {
//	    if (itemIds == null || itemIds.isEmpty()) {
//	        redirectAttributes.addFlashAttribute("error", "No items selected!");
//	        return "redirect:/advisor/additems/" + recordId;
//	    }
//
//	    ServiceRecord record = serviceRecordService.getRecordById(recordId);
//
//	    for (Integer itemId : itemIds) {
//	        String qtyParam = "qty__" + itemId;
//	        String qtyStr = request.getParameter(qtyParam);
//	        int quantity = 1;
//
//	        try {
//	            quantity = Integer.parseInt(qtyStr);
//	            if (quantity < 1) quantity = 1;
//	        } catch (NumberFormatException e) {
//	            // ignore invalid or missing input, fallback to 1
//	        }
//
//	        ServiceItem item = serviceItemService.getItemById(itemId); // You must implement this
//	        ServiceRecordItem sri = new ServiceRecordItem();
//	        sri.setServiceItem(item);
//	        sri.setServiceRecord(record);
//	        sri.setQuantity(quantity);
//
//	        serviceRecordItemRepository.save(sri); // Inject this repo
//	    }
//
//	    record.setStatus("Completed");
//	    serviceRecordService.save(record);
//
//	    redirectAttributes.addFlashAttribute("success", "Service completed and items recorded.");
//	    return "redirect:/advisor/dashboard";
//	}
//
//}
