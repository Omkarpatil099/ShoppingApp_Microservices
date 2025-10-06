package com.example.order_service;

import com.example.order_service.controller.OrderController;
import com.example.order_service.dto.OrderRequest;
import com.example.order_service.exception.CustomerNotFoundException;
import com.example.order_service.exception.InsufficientStockException;
import com.example.order_service.exception.ProductNotFoundException;
import com.example.order_service.model.Customer;
import com.example.order_service.model.Order;
import com.example.order_service.model.OrderItem;
import com.example.order_service.model.Product;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.web.client.RestTemplate;

import java.util.Arrays;
import java.util.Collection;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class OrderControllerTest {

    @InjectMocks
    private OrderController orderController;

    @Mock
    private RestTemplate restTemplate;

    @BeforeEach
    public void setup() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    public void testCreateOrder_Success() {
        Customer mockCustomer = new Customer();
        Product mockProduct = new Product();

        when(restTemplate.getForObject("http://localhost:8083/customers/1", Customer.class))
                .thenReturn(mockCustomer);
        when(restTemplate.getForObject("http://localhost:8082/products/1", Product.class))
                .thenReturn(mockProduct);

        OrderItem item = new OrderItem(1, 2); // order 2 laptops
        OrderRequest request = new OrderRequest(1, Arrays.asList(item));

        String response = orderController.createOrder(request);

        assertTrue(response.contains("Order created with ID"));
        assertEquals(3, mockProduct.getStock()); // stock reduced
        verify(restTemplate, times(1)).put("http://localhost:8082/products/1", mockProduct);
    }

    @Test
    public void testCreateOrder_InvalidCustomer() {
        when(restTemplate.getForObject("http://localhost:8083/customers/99", Customer.class))
                .thenThrow(new RuntimeException());

        OrderRequest request = new OrderRequest(99, Arrays.asList(new OrderItem(1, 1)));

        CustomerNotFoundException ex = assertThrows(CustomerNotFoundException.class,
                () -> orderController.createOrder(request));
        assertEquals("Customer ID 99 not found", ex.getMessage());
    }

    @Test
    public void testCreateOrder_ProductNotFound() {
        Customer mockCustomer = new Customer();
        when(restTemplate.getForObject("http://localhost:8083/customers/1", Customer.class))
                .thenReturn(mockCustomer);
        when(restTemplate.getForObject("http://localhost:8082/products/99", Product.class))
                .thenThrow(new RuntimeException());

        OrderRequest request = new OrderRequest(1, Arrays.asList(new OrderItem(99, 1)));

        ProductNotFoundException ex = assertThrows(ProductNotFoundException.class,
                () -> orderController.createOrder(request));
        assertEquals("Product ID 99 not found", ex.getMessage());
    }

    @Test
    public void testCreateOrder_InsufficientStock() {
        Customer mockCustomer = new Customer();
        Product mockProduct = new Product(); // only 1 in stock

        when(restTemplate.getForObject("http://localhost:8083/customers/1", Customer.class))
                .thenReturn(mockCustomer);
        when(restTemplate.getForObject("http://localhost:8082/products/1", Product.class))
                .thenReturn(mockProduct);

        OrderRequest request = new OrderRequest(1, Arrays.asList(new OrderItem(1, 2))); // ordering 2

        InsufficientStockException ex = assertThrows(InsufficientStockException.class,
                () -> orderController.createOrder(request));
        assertEquals("Insufficient stock for product ID 1", ex.getMessage());
    }

    @Test
    public void testGetAllOrders() {
        Collection<Order> orders = orderController.getAllOrders();
        assertNotNull(orders);
    }
}
