package com.example.order_service.service;

import com.example.order_service.dto.OrderRequest;
import com.example.order_service.model.Order;
import java.util.List;

public interface OrderService {
    Order placeOrder(OrderRequest orderRequest);
    Order getOrderById(int id);
    List<Order> getAllOrders();
    void cancelOrder(int id);
}
