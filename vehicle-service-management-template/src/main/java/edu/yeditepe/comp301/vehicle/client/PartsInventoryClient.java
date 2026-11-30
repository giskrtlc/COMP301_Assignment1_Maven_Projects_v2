package edu.yeditepe.comp301.vehicle.client;

import edu.yeditepe.comp301.vehicle.exception.InventoryServiceUnavailableException;
import edu.yeditepe.comp301.vehicle.exception.ResourceNotFoundException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;

import java.math.BigDecimal;

@Component
public class PartsInventoryClient {

    private final RestClient client;

    public PartsInventoryClient(RestClient.Builder b, @Value("${parts.inventory.base-url}") String url) {
        client = b.baseUrl(url).build();
    }

    public PartResponse getPart(Long partId) {
        try {
            return client.get()
                    .uri("/api/parts/{id}", partId)
                    .retrieve()
                    .body(PartResponse.class);
        } catch (HttpClientErrorException.NotFound e) {
            throw new ResourceNotFoundException("Part not found: " + partId);
        } catch (ResourceAccessException | HttpServerErrorException e) {
            throw new InventoryServiceUnavailableException("Parts Inventory Service is unavailable");
        }
    }

    public AvailabilityResponse checkAvailability(Long partId, int quantity) {
        try {
            return client.get()
                    .uri("/api/parts/{id}/availability?quantity={quantity}", partId, quantity)
                    .retrieve()
                    .body(AvailabilityResponse.class);
        } catch (HttpClientErrorException.NotFound e) {
            throw new ResourceNotFoundException("Part not found: " + partId);
        } catch (ResourceAccessException | HttpServerErrorException e) {
            throw new InventoryServiceUnavailableException("Parts Inventory Service is unavailable");
        }
    }

    public record PartResponse(Long id, String partName, BigDecimal unitPrice, int availableQuantity) {
    }

    public record AvailabilityResponse(Long partId, int requestedQuantity, int availableQuantity, boolean available) {
    }
}
