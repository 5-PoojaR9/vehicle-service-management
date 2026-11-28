package com.example.customerapi.controller;

import com.example.customerapi.model.ServiceItem;
import com.example.customerapi.service.ServiceItemService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/items")
public class ServiceItemController {

    @Autowired
    private ServiceItemService itemService;

    @GetMapping
    public List<ServiceItem> getAllItems() {
        return itemService.getAllItems();
    }

    @GetMapping("/{id}")
    public ServiceItem getItemById(@PathVariable int id) {
        return itemService.getItemById(id);
    }

    @PostMapping
    public ServiceItem addItem(@RequestBody ServiceItem item) {
        return itemService.addItem(item);
    }

    @PutMapping
    public ServiceItem updateItem(@RequestBody ServiceItem item) {
        return itemService.updateItem(item);
    }

//    @DeleteMapping("/{id}")
//    public void deleteItem(@PathVariable int id) {
//        itemService.deleteItem(id);
//    }
}
