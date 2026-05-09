package com.bits.scalableservices.order.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.bits.scalableservices.order.client.CatalogClient;
import com.bits.scalableservices.order.dto.CatalogProductResponse;
import com.bits.scalableservices.order.dto.CreateOrderRequest;
import com.bits.scalableservices.order.dto.OrderItemRequest;
import com.bits.scalableservices.order.dto.OrderResponse;
import com.bits.scalableservices.order.exception.OrderCreationException;
import com.bits.scalableservices.order.repository.PurchaseOrderRepository;
import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class OrderServiceTest {

    @Mock
    private PurchaseOrderRepository purchaseOrderRepository;

    @Mock
    private CatalogClient catalogClient;

    @InjectMocks
    private OrderService orderService;

    @Test
    void shouldCreateOrderWhenCatalogReturnsAvailableProduct() {
        CatalogProductResponse product = new CatalogProductResponse(
                1L,
                "SKU-IPHONE-16",
                "iPhone 16 Pro",
                "Phone",
                new BigDecimal("129999.00"),
                25,
                "Mobiles",
                true,
                OffsetDateTime.now(),
                OffsetDateTime.now());

        CreateOrderRequest request = new CreateOrderRequest(
                "Alice",
                "alice@example.com",
                "Bangalore",
                List.of(new OrderItemRequest(1L, 2)));

        when(catalogClient.getProduct(1L)).thenReturn(product);
        when(purchaseOrderRepository.save(org.mockito.ArgumentMatchers.any()))
                .thenAnswer(invocation -> {
                    var order = invocation.<com.bits.scalableservices.order.entity.PurchaseOrder>getArgument(0);
                    order.setId(101L);
                    return order;
                });

        OrderResponse response = orderService.createOrder(request);

        assertEquals(101L, response.id());
        assertEquals(new BigDecimal("259998.00"), response.totalAmount());
        assertEquals(1, response.items().size());
        verify(catalogClient).reduceInventory(1L, 2);
    }

    @Test
    void shouldRejectOrderWhenRequestedQuantityExceedsStock() {
        CatalogProductResponse product = new CatalogProductResponse(
                1L,
                "SKU-IPHONE-16",
                "iPhone 16 Pro",
                "Phone",
                new BigDecimal("129999.00"),
                1,
                "Mobiles",
                true,
                OffsetDateTime.now(),
                OffsetDateTime.now());

        CreateOrderRequest request = new CreateOrderRequest(
                "Bob",
                "bob@example.com",
                "Hyderabad",
                List.of(new OrderItemRequest(1L, 3)));

        when(catalogClient.getProduct(1L)).thenReturn(product);

        assertThrows(OrderCreationException.class, () -> orderService.createOrder(request));
        verify(catalogClient, never()).reduceInventory(eq(1L), anyInt());
    }
}

