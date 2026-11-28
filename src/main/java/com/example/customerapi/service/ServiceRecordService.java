package com.example.customerapi.service;

import com.example.customerapi.model.ServiceItem;
import com.example.customerapi.model.ServiceRecord;
import com.example.customerapi.model.ServiceRecordItem;
import com.example.customerapi.repository.ServiceItemRepository;
import com.example.customerapi.repository.ServiceRecordItemRepository;
import com.example.customerapi.repository.ServiceRecordRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class ServiceRecordService {

    @Autowired
    private ServiceRecordRepository serviceRecordRepository;
    
    
    @Autowired
    private ServiceItemRepository itemRepository;
    
    
    @Autowired
    private ServiceRecordItemRepository recordItemRepo;
    

    public List<ServiceRecord> getAllRecords() {
        return serviceRecordRepository.findAll();
    }
    
    public List<ServiceRecord> getRecordsByStatus(String status) {
        return serviceRecordRepository.findByStatus(status);
    }


    public ServiceRecord getRecordById(int id) {
        return serviceRecordRepository.findById(id).orElse(null);
    }

    public ServiceRecord addRecord(ServiceRecord record) {
        return serviceRecordRepository.save(record);
    }

    public ServiceRecord updateRecord(ServiceRecord record) {
        return serviceRecordRepository.save(record);
    }

    public void deleteRecord(int id) {
        serviceRecordRepository.deleteById(id);
    }
    
    public void save(ServiceRecord record) {
        serviceRecordRepository.save(record);
    }
    
    public void addItemsAndComplete(int recordId, Map<Integer, Integer> itemIdToQtyMap) {
        ServiceRecord record = serviceRecordRepository.findById(recordId).orElse(null);
        if (record == null) return;

        List<ServiceRecordItem> recordItems = new ArrayList<>();

        for (Map.Entry<Integer, Integer> entry : itemIdToQtyMap.entrySet()) {
            Integer itemId = entry.getKey();
            Integer qty = entry.getValue();

            ServiceItem item = itemRepository.findById(itemId).orElse(null);
            if (item != null) {
                ServiceRecordItem sri = new ServiceRecordItem();
                sri.setServiceRecord(record);
                sri.setServiceItem(item);
                sri.setQuantity(qty);
                recordItems.add(sri);
            }
        }

        recordItemRepo.saveAll(recordItems);
        record.setStatus("Completed");
        record.setServiceRecordItems(recordItems);
        serviceRecordRepository.save(record);
    }


    

}
