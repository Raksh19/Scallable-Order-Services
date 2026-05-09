package com.bits.scalableservices.order.service;

import com.bits.scalableservices.order.client.CatalogClient;
import com.bits.scalableservices.order.dto.CatalogProductResponse;
import com.bits.scalableservices.order.dto.CreateOrderRequest;
import com.bits.scalableservices.order.dto.OrderItemRequest;
import com.bits.scalableservices.order.dto.OrderLineResponse;
import com.bits.scalableservices.order.dto.OrderResponse;
import com.bits.scalableservices.order.entity.OrderLineItem;
import com.bits.scalableservices.order.entity.OrderStatus;
import com.bits.scalableservices.order.entity.PurchaseOrder;
import com.bits.scalableservices.order.exception.OrderCreationException;
import com.bits.scalableservices.order.exception.OrderNotFoundException;
import com.bits.scalableservices.order.repository.PurchaseOrderRepository;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class OrderService {

    private final PurchaseOrderRepository purchaseOrderRepository;
    private final CatalogClient catalogClient;

    public OrderService(PurchaseOrderRepository purchaseOrderRepository, CatalogClient catalogClient) {
        this.purchaseOrderRepository = purchaseOrderRepository;
        this.catalogClient = catalogClient;
    }

    public OrderResponse createOrder(CreateOrderRequest request) {
        PurchaseOrder purchaseOrder = new PurchaseOrder();
        purchaseOrder.setCustomerName(request.customerName().trim());
        purchaseOrder.setCustomerEmail(request.customerEmail().trim());
        purchaseOrder.setShippingAddress(request.shippingAddress().trim());
        purchaseOrder.setStatus(OrderStatus.CREATED);

        List<OrderLineItem> lineItems = new ArrayList<>();
        BigDecimal totalAmount = BigDecimal.ZERO;

        for (OrderItemRequest itemRequest : request.items()) {
            CatalogProductResponse product = catalogClient.getProduct(itemRequest.productId());
            validateProduct(product, itemRequest.quantity());
            catalogClient.reduceInventory(product.id(), itemRequest.quantity());

            OrderLineItem lineItem = new OrderLineItem();
            lineItem.setProductId(product.id());
            lineItem.setSku(product.sku());
            lineItem.setProductName(product.name());
            lineItem.setQuantity(itemRequest.quantity());
            lineItem.setUnitPrice(product.price());
            BigDecimal lineTotal = product.price().multiply(BigDecimal.valueOf(itemRequest.quantity()));
            lineItem.setLineTotal(lineTotal);
            lineItems.add(lineItem);
            totalAmount = totalAmount.add(lineTotal);
        }

        purchaseOrder.setTotalAmount(totalAmount);
        lineItems.forEach(purchaseOrder::addLineItem);
        return toResponse(purchaseOrderRepository.save(purchaseOrder));
    }

    @Transactional(readOnly = true)
    public List<OrderResponse> getOrders() {
        return purchaseOrderRepository.findAll()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public OrderResponse getOrderById(Long id) {
        PurchaseOrder purchaseOrder = purchaseOrderRepository.findById(id)
                .orElseThrow(() -> new OrderNotFoundException("Order not found for id: " + id));
        return toResponse(purchaseOrder);
    }

    private void validateProduct(CatalogProductResponse product, int requestedQuantity) {
        if (product == null) {
            throw new OrderCreationException("Catalog-service returned an empty product response.");
        }
        if (!product.active()) {
            throw new OrderCreationException("Product is inactive and cannot be ordered: " + product.id());
        }
        if (product.quantityAvailable() < requestedQuantity) {
            throw new OrderCreationException(
                    "Requested quantity exceeds available stock for product id " + product.id());
        }
    }

    private OrderResponse toResponse(PurchaseOrder purchaseOrder) {
        return new OrderResponse(
                purchaseOrder.getId(),
                purchaseOrder.getCustomerName(),
                purchaseOrder.getCustomerEmail(),
                purchaseOrder.getShippingAddress(),
                purchaseOrder.getStatus(),
                purchaseOrder.getTotalAmount(),
                purchaseOrder.getCreatedAt(),
                purchaseOrder.getUpdatedAt(),
                purchaseOrder.getLineItems().stream()
                        .map(lineItem -> new OrderLineResponse(
                                lineItem.getProductId(),
                                lineItem.getSku(),
                                lineItem.getProductName(),
                                lineItem.getQuantity(),
                                lineItem.getUnitPrice(),
                                lineItem.getLineTotal()))
                        .toList());
    }
}

