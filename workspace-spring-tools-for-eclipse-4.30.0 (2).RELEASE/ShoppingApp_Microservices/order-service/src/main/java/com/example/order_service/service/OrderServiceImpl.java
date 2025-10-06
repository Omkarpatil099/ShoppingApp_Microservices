package com.example.order_service.service;

import com.example.order_service.dto.OrderRequest;
import com.example.order_service.exception.CustomerNotFoundException;
import com.example.order_service.exception.ProductNotFoundException;
import com.example.order_service.exception.InsufficientStockException;
import com.example.order_service.model.Order;
import com.example.order_service.model.OrderItem;
import com.example.order_service.model.Product;
import com.example.order_service.model.Customer;
import com.example.order_service.repository.OrderRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.List;

@Service
public class OrderServiceImpl implements OrderService {

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private RestTemplate restTemplate;

    @Override
    public Order placeOrder(OrderRequest orderRequest) {
        // Validate customer via Eureka-resolved service
        Customer customer = restTemplate.getForObject(
                "http://customer-service/customers/" + orderRequest.getCustomerId(), Customer.class
        );
        if (customer == null)
            throw new CustomerNotFoundException("Customer ID " + orderRequest.getCustomerId() + " not found");

        Order order = new Order();
        order.setCustomerId(orderRequest.getCustomerId());

        for (OrderItem item : orderRequest.getItems()) {
            // Fetch product details from Product Service
            Product product = restTemplate.getForObject(
                    "http://product-service/products/" + item.getProductId(), Product.class
            );
            if (product == null)
                throw new ProductNotFoundException("Product ID " + item.getProductId() + " not found");

            // Check stock
            if (product.getStock() < item.getQuantity())
                throw new InsufficientStockException("Insufficient stock for product ID " + item.getProductId());

            // Update product stock in Product Service
            product.setStock(product.getStock() - item.getQuantity());
            restTemplate.put("http://product-service/products/" + product.getId(), product);

            // Associate item with the order
            item.setOrder(order);
        }

        order.setItems(orderRequest.getItems());
        return orderRepository.save(order);
    }

    @Override
    public Order getOrderById(int id) {
        return orderRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Order not found"));
    }

    @Override
    public List<Order> getAllOrders() {
        return orderRepository.findAll();
    }

    @Override
    public void cancelOrder(int id) {
        Order order = getOrderById(id);

        // Restore stock via Product Service
        for (OrderItem item : order.getItems()) {
            Product product = restTemplate.getForObject(
                    "http://product-service/products/" + item.getProductId(), Product.class
            );
            if (product != null) {
                product.setStock(product.getStock() + item.getQuantity());
                restTemplate.put("http://product-service/products/" + product.getId(), product);
            }
        }

        orderRepository.deleteById(id);
    }
}
