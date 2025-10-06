package com.example.order_service.controller;

import com.example.order_service.dto.OrderRequest;
import com.example.order_service.exception.CustomerNotFoundException;
import com.example.order_service.exception.InsufficientStockException;
import com.example.order_service.exception.ProductNotFoundException;
import com.example.order_service.model.Order;
import com.example.order_service.service.OrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/orders")
public class OrderController {

    @Autowired
    private OrderService orderService;

    @PostMapping
    public String createOrder(@RequestBody OrderRequest orderRequest) {
        try {
            Order order = orderService.placeOrder(orderRequest);
            return "Order created with ID " + order.getId();
        } catch (CustomerNotFoundException | ProductNotFoundException | InsufficientStockException e) {
            throw e; // Let global exception handler or test capture this
        }
    }

    @GetMapping
    public List<Order> getAllOrders() {
        return orderService.getAllOrders();
    }

    @GetMapping("/{id}")
    public Order getOrderById(@PathVariable int id) {
        return orderService.getOrderById(id);
    }

    @DeleteMapping("/{id}")
    public String cancelOrder(@PathVariable int id) {
        orderService.cancelOrder(id);
        return "Order with ID " + id + " cancelled";
    }
}
