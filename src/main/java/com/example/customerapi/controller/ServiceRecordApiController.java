package com.example.customerapi.controller;

import com.example.customerapi.model.ServiceRecord;
import com.example.customerapi.service.ServiceRecordService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/** JSON API for service records (admin login required). */
@RestController
@RequestMapping("/api/records")
public class ServiceRecordApiController {

    @Autowired
    private ServiceRecordService serviceRecordService;

    @GetMapping
    public List<ServiceRecord> getAllRecords() {
        return serviceRecordService.getAllRecords();
    }

    @GetMapping("/{id}")
    public ResponseEntity<ServiceRecord> getRecordById(@PathVariable int id) {
        ServiceRecord record = serviceRecordService.getRecordById(id);
        return record == null ? ResponseEntity.notFound().build() : ResponseEntity.ok(record);
    }

    /** Body example: {"vehicleId": 1, "serviceDate": "2026-12-01", "status": "Scheduled"} */
    @PostMapping
    public ResponseEntity<?> addRecord(@RequestBody Map<String, String> body) {
        try {
            int vehicleId = Integer.parseInt(body.getOrDefault("vehicleId", ""));
            java.time.LocalDate date = java.time.LocalDate.parse(body.getOrDefault("serviceDate", ""));
            String error = serviceRecordService.schedule(vehicleId, date,
                    body.getOrDefault("status", ServiceRecord.SCHEDULED));
            if (error != null) return ResponseEntity.badRequest().body(Map.of("error", error));
            return ResponseEntity.ok(Map.of("message", "Service scheduled"));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", "Send vehicleId and serviceDate (yyyy-MM-dd)."));
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteRecord(@PathVariable int id) {
        if (serviceRecordService.getRecordById(id) == null) return ResponseEntity.notFound().build();
        serviceRecordService.deleteRecord(id);
        return ResponseEntity.noContent().build();
    }
}
