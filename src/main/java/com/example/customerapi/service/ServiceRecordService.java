package com.example.customerapi.service;

import com.example.customerapi.model.ServiceItem;
import com.example.customerapi.model.ServiceRecord;
import com.example.customerapi.model.ServiceRecordItem;
import com.example.customerapi.model.Vehicle;
import com.example.customerapi.repository.ServiceItemRepository;
import com.example.customerapi.repository.ServiceRecordRepository;
import com.example.customerapi.repository.VehicleRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Service records move through: Scheduled / In Progress -> Completed -> Paid -> Dispatched.
 * Methods that change a record return an error message, or null when it worked.
 */
@Service
public class ServiceRecordService {

    @Autowired
    private ServiceRecordRepository serviceRecordRepository;

    @Autowired
    private ServiceItemRepository itemRepository;

    @Autowired
    private VehicleRepository vehicleRepository;

    public List<ServiceRecord> getAllRecords() {
        return serviceRecordRepository.findAll();
    }

    public List<ServiceRecord> getRecordsByStatus(String... statuses) {
        return serviceRecordRepository.findByStatusIn(List.of(statuses));
    }

    /** The most recent service record of each vehicle, keyed by vehicle id. */
    public Map<Integer, ServiceRecord> getLatestRecordPerVehicle() {
        Map<Integer, ServiceRecord> latest = new HashMap<>();
        for (ServiceRecord record : serviceRecordRepository.findAll()) {
            if (record.getVehicle() == null) continue;
            latest.merge(record.getVehicle().getId(), record,
                    (a, b) -> a.getId() > b.getId() ? a : b);
        }
        return latest;
    }

    public ServiceRecord getRecordById(int id) {
        return serviceRecordRepository.findById(id).orElse(null);
    }

    /** True for statuses the admin can still edit and the advisor can still work on. */
    public static boolean isOpen(String status) {
        return ServiceRecord.SCHEDULED.equals(status) || ServiceRecord.IN_PROGRESS.equals(status);
    }

    public String schedule(int vehicleId, LocalDate serviceDate, String status) {
        Vehicle vehicle = vehicleRepository.findById(vehicleId).orElse(null);
        if (vehicle == null) return "Vehicle not found.";
        if (serviceDate == null) return "Please choose a service date.";
        if (!isOpen(status)) return "New services must be Scheduled or In Progress.";

        ServiceRecord record = new ServiceRecord();
        record.setVehicle(vehicle);
        record.setServiceDate(serviceDate);
        record.setStatus(status);
        serviceRecordRepository.save(record);
        return null;
    }

    /** Changes only the date and status, so the vehicle and items stay attached. */
    public String updateDateAndStatus(int recordId, LocalDate serviceDate, String status) {
        ServiceRecord record = getRecordById(recordId);
        if (record == null) return "Service record not found.";
        if (!isOpen(record.getStatus())) return "Only Scheduled or In Progress records can be edited.";
        if (serviceDate == null) return "Please choose a service date.";
        if (!isOpen(status)) return "Status must be Scheduled or In Progress. Use the advisor page to complete a service.";

        record.setServiceDate(serviceDate);
        record.setStatus(status);
        serviceRecordRepository.save(record);
        return null;
    }

    @Transactional
    public String addItemsAndComplete(int recordId, Map<Integer, Integer> itemIdToQtyMap) {
        ServiceRecord record = getRecordById(recordId);
        if (record == null) return "Service record not found.";
        if (!isOpen(record.getStatus())) return "This service is already completed.";
        if (itemIdToQtyMap == null || itemIdToQtyMap.isEmpty()) return "Please select at least one item.";

        for (Map.Entry<Integer, Integer> entry : itemIdToQtyMap.entrySet()) {
            ServiceItem item = itemRepository.findById(entry.getKey()).orElse(null);
            if (item == null) return "Item " + entry.getKey() + " was not found.";

            ServiceRecordItem sri = new ServiceRecordItem();
            sri.setServiceRecord(record);
            sri.setServiceItem(item);
            sri.setQuantity(Math.max(1, entry.getValue()));
            record.getServiceRecordItems().add(sri);
        }

        record.setStatus(ServiceRecord.COMPLETED);
        serviceRecordRepository.save(record);
        return null;
    }

    public String markPaid(int recordId) {
        return moveStatus(recordId, ServiceRecord.COMPLETED, ServiceRecord.PAID,
                "Payment can only be taken for completed services.");
    }

    public String markDispatched(int recordId) {
        return moveStatus(recordId, ServiceRecord.PAID, ServiceRecord.DISPATCHED,
                "A vehicle can only be dispatched after payment.");
    }

    private String moveStatus(int recordId, String from, String to, String wrongStatusMessage) {
        ServiceRecord record = getRecordById(recordId);
        if (record == null) return "Service record not found.";
        if (!from.equals(record.getStatus())) return wrongStatusMessage;
        record.setStatus(to);
        serviceRecordRepository.save(record);
        return null;
    }

    public void deleteRecord(int id) {
        serviceRecordRepository.deleteById(id);
    }
}
