package com.example.customerapi.model;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.util.List;

@Entity
public class ServiceRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    private LocalDate serviceDate;
    private String status; // e.g., Scheduled, In Progress, Completed
    
    
//    @ManyToOne(fetch = FetchType.EAGER)
//    private User advisor;
    @OneToMany(mappedBy = "serviceRecord", cascade = CascadeType.ALL, fetch=FetchType.LAZY)
    private List<ServiceRecordItem> serviceRecordItems;
    
    @ManyToOne
    @JoinColumn(name = "user_id")
    private Vehicle vehicle;
  
//    @ManyToOne
//    @JoinColumn(name = "vehicle_id")
//    private Vehicle vehicle;
    
    @ManyToMany
    @JoinTable(
        name = "service_record_items",
        joinColumns = @JoinColumn(name = "service_record_id"),
        inverseJoinColumns = @JoinColumn(name = "service_item_id")
    )
    private List<ServiceItem> items;

    // Getters and Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public LocalDate getServiceDate() { return serviceDate; }
    public void setServiceDate(LocalDate serviceDate) { this.serviceDate = serviceDate; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public Vehicle getVehicle() { return vehicle; }
    public void setVehicle(Vehicle vehicle) { this.vehicle = vehicle; }
    
    public List<ServiceItem> getItems() {
        return items;
    }

    public void setItems(List<ServiceItem> items) {
        this.items = items;
    }
    
    public List<ServiceRecordItem> getServiceRecordItems() {
        return serviceRecordItems;
    }

    public void setServiceRecordItems(List<ServiceRecordItem> serviceRecordItems) {
        this.serviceRecordItems = serviceRecordItems;
    }
    
}
