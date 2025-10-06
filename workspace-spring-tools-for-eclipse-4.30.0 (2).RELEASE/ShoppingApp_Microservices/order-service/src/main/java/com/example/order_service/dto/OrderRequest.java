package com.example.order_service.dto;

import com.example.order_service.model.OrderItem;

import java.util.List;

public class OrderRequest {

    private int customerId;
    private List<OrderItem> items;

    public OrderRequest() {}

    public OrderRequest(int customerId, List<OrderItem> items) {
        this.customerId = customerId;
        this.items = items;
    }

    // Getters and setters
    public int getCustomerId() { return customerId; }
    public void setCustomerId(int customerId) { this.customerId = customerId; }
    public List<OrderItem> getItems() { return items; }
    public void setItems(List<OrderItem> items) { this.items = items; }
}
