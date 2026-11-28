package com.example.customerapi.controller;

import com.example.customerapi.model.ServiceRecord;
import com.example.customerapi.model.Vehicle;
import com.example.customerapi.repository.ServiceRecordRepository;
import com.example.customerapi.repository.VehicleRepository;
import com.example.customerapi.service.ServiceRecordService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
@RequestMapping("/admin")
public class ServiceRecordController {

    @Autowired
    private ServiceRecordService serviceRecordService;
    @Autowired
    private ServiceRecordRepository serviceRecordRepository;
    
    @Autowired
    private VehicleRepository vehicleRepository;

//   @GetMapping("/servicerecord")
//    public List<ServiceRecord> getAllRecords() {
//        return serviceRecordService.getAllRecords();
//   }
   
   
 @GetMapping("/servicerecord")
 public String listOfVehicles(Model model) {
 List<ServiceRecord> records = serviceRecordService.getAllRecords();
 for (ServiceRecord r : records) {
 if (r.getVehicle() == null) {
 System.out.println("Vehicle is null for record ID: " + r.getId());
 }
}
 model.addAttribute("records", records);
 return "scheduled_vehicles";
 }

    @GetMapping("/servicerecord/{id}")
    public ServiceRecord getRecordById(@PathVariable int id) {
        return serviceRecordService.getRecordById(id);
    }
    
    @PostMapping("/addrecord")
    public ServiceRecord addRecord(@RequestBody ServiceRecord record) {
        if (record.getVehicle() == null) {
            throw new IllegalArgumentException("Vehicle cannot be null");
        }
        return serviceRecordService.addRecord(record);
    }


//    @PutMapping("/updaterecord")
//    public ServiceRecord updateRecord(@RequestBody ServiceRecord record) {
//        return serviceRecordService.updateRecord(record);
//    }

    @DeleteMapping("/deleterecord/{id}")
    public void deleteRecord(@PathVariable int id) {
        serviceRecordService.deleteRecord(id);
    }
//    
//    @GetMapping("/invoice/{id}")
//    public String showInvoice(@PathVariable int id, Model model) {
//        ServiceRecord record = serviceRecordService.getRecordById(id);
//
//        double grandTotal = 0;
//        if (record.getServiceRecordItems() != null) {
//            grandTotal = record.getServiceRecordItems().stream()
//                    .mapToDouble(item -> item.getQuantity() * item.getServiceItem().getPrice())
//                    .sum();
//        }
//
//        model.addAttribute("record", record);
//        model.addAttribute("grandTotal", grandTotal);
//        return "invoice_template";
//    }
    
    @GetMapping("/invoice/{id}")
    public String showInvoice(@PathVariable int id, Model model) {
        ServiceRecord record = serviceRecordService.getRecordById(id);

        double grandTotal = record.getServiceRecordItems().stream()
            .mapToDouble(item -> item.getQuantity() * item.getServiceItem().getPrice())
            .sum();

        model.addAttribute("record", record);
        model.addAttribute("grandTotal", grandTotal);

        return "invoice_template";
    }


}
