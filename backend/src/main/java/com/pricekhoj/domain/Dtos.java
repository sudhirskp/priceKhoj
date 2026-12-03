package com.pricekhoj.domain;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

public class Dtos {
    public record Quantity(BigDecimal amount, String unit) {}
    public record Offer(String id, String platform, String title, String brand, String variant, Quantity quantity,
                        BigDecimal listedPrice, BigDecimal mrp, BigDecimal deliveryFee, BigDecimal handlingFee,
                        BigDecimal estimatedTotal, BigDecimal unitPrice, String unitLabel, String stockStatus,
                        String deliveryEstimate, String outboundUrl, String dataStatus, Instant updatedAt,
                        int matchConfidence, String actionLabel) {}
    public record Product(String id, String name, String brand, String category, String imageUrl,
                          Quantity quantity, String variant, String description, List<Offer> offers) {}
    public record SearchResponse(boolean demo, String query, String normalizedQuery, int resultCount,
                                 List<Product> products, String locationLabel, String dataSource,
                                 String status, String statusMessage) {}
    public record ProviderStatus(String id, String name, String status, String capabilities,
                                 Instant lastSuccessfulSync, String lastError) {}
    public record Location(String id, String label, String pinCode, String city) {}
    public record Alert(String id, String productId, BigDecimal targetPrice, boolean active) {}
    public record WatchlistItem(String id, String productId, String name, String brand) {}
    public record ShoppingListItem(String id, String productId, String name, int quantity, String preferredBrand) {}
    public record BasketOption(String strategy, String platform, BigDecimal subtotal,
                               BigDecimal fees, BigDecimal estimatedTotal, boolean complete,
                               List<String> unavailableItems, boolean demo) {}
}
