package com.example.customerapi.service;

import com.example.customerapi.model.ServiceItem;
import com.example.customerapi.repository.ServiceItemRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ServiceItemService {

    @Autowired
    private ServiceItemRepository itemRepository;

    public List<ServiceItem> getAllItems() {
        return itemRepository.findAll();
    }

    public ServiceItem getItemById(int id) {
        return itemRepository.findById(id).orElse(null);
    }

    public ServiceItem addItem(ServiceItem item) {
        return itemRepository.save(item);
    }

    public ServiceItem updateItem(ServiceItem item) {
        return itemRepository.save(item);
    }

    public void deleteItem(int id) {
        itemRepository.deleteById(id);
    }
}
