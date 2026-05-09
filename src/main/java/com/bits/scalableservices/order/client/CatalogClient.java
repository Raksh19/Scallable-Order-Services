package com.bits.scalableservices.order.client;

import com.bits.scalableservices.order.dto.CatalogProductResponse;
import com.bits.scalableservices.order.exception.OrderCreationException;
import java.util.Map;
import org.springframework.http.HttpStatusCode;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

@Component
public class CatalogClient {

    private final RestClient catalogRestClient;

    public CatalogClient(RestClient catalogRestClient) {
        this.catalogRestClient = catalogRestClient;
    }

    public CatalogProductResponse getProduct(Long productId) {
        try {
            return catalogRestClient.get()
                    .uri("/api/v1/products/{id}", productId)
                    .retrieve()
                    .onStatus(HttpStatusCode::isError, (request, response) -> {
                        throw new OrderCreationException("Catalog service rejected product lookup for id: " + productId);
                    })
                    .body(CatalogProductResponse.class);
        } catch (RestClientException exception) {
            throw new OrderCreationException("Unable to fetch product details from catalog-service. " + exception.getMessage());
        }
    }

    public void reduceInventory(Long productId, int quantity) {
        try {
            catalogRestClient.patch()
                    .uri("/api/v1/products/{id}/inventory", productId)
                    .body(Map.of("quantityDelta", -quantity))
                    .retrieve()
                    .onStatus(HttpStatusCode::isError, (request, response) -> {
                        throw new OrderCreationException("Catalog service rejected inventory update for product id: " + productId);
                    })
                    .toBodilessEntity();
        } catch (RestClientException exception) {
            throw new OrderCreationException("Unable to update catalog inventory. " + exception.getMessage());
        }
    }
}

