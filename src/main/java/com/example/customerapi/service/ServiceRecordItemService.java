package com.example.customerapi.service;

import com.example.customerapi.model.ServiceRecord;
import com.example.customerapi.model.ServiceRecordItem;
import com.example.customerapi.repository.ServiceRecordItemRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class ServiceRecordItemService {

    @Autowired
    private ServiceRecordItemRepository repo;

    public void saveItems(List<ServiceRecordItem> items) {
        repo.saveAll(items);
    }

    public List<ServiceRecordItem> getItemsByRecord(ServiceRecord record) {
        return repo.findByServiceRecord(record);
    }

    // For PDF helper: Map of Item ID to Quantity
    public Map<Integer, Integer> getItemQuantities(ServiceRecord record) {
        List<ServiceRecordItem> list = repo.findByServiceRecord(record);
        Map<Integer, Integer> map = new HashMap<>();
        for (ServiceRecordItem sri : list) {
            map.put(sri.getServiceItem().getId(), sri.getQuantity());
        }
        return map;
    }
}