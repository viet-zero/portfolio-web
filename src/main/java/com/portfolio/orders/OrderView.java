package com.portfolio.orders;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record OrderView(Long id, String orderNumber, Long buyerId, String buyerName,
                        Long sellerId, String sellerName, String status, BigDecimal totalAmount,
                        String currency, String buyerRequirements, LocalDateTime orderedAt,
                        LocalDateTime dueAt, LocalDateTime completedAt, OrderLineView item,
                        List<OrderEventView> events, List<DeliveryView> deliveries) { }
