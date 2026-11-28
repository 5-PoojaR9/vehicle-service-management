package com.example.customerapi.model;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
public class ServiceRecord {

    // Status values used across the app, in the order a service moves through them
    public static final String SCHEDULED = "Scheduled";
    public static final String IN_PROGRESS = "In Progress";
    public static final String COMPLETED = "Completed";
    public static final String PAID = "Paid";
    public static final String DISPATCHED = "Dispatched";

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    private LocalDate serviceDate;
    private String status;

    @OneToMany(mappedBy = "serviceRecord", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<ServiceRecordItem> serviceRecordItems = new ArrayList<>();

    @ManyToOne
    @JoinColumn(name = "vehicle_id")
    private Vehicle vehicle;

    // Getters and Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public LocalDate getServiceDate() { return serviceDate; }
    public void setServiceDate(LocalDate serviceDate) { this.serviceDate = serviceDate; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public Vehicle getVehicle() { return vehicle; }
    public void setVehicle(Vehicle vehicle) { this.vehicle = vehicle; }

    public List<ServiceRecordItem> getServiceRecordItems() { return serviceRecordItems; }
    public void setServiceRecordItems(List<ServiceRecordItem> serviceRecordItems) {
        this.serviceRecordItems = serviceRecordItems;
    }

    /** Total price of all items on this record. */
    public double getGrandTotal() {
        if (serviceRecordItems == null) return 0;
        return serviceRecordItems.stream()
                .filter(i -> i.getServiceItem() != null)
                .mapToDouble(i -> i.getQuantity() * i.getServiceItem().getPrice())
                .sum();
    }
}
