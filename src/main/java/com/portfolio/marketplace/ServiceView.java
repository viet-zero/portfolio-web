package com.portfolio.marketplace;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record ServiceView(Long id, Long sellerId, String sellerName, Long categoryId,
                          String categoryName, String title, String slug, String description,
                          String status, int deliveryDays, BigDecimal startingPrice,
                          LocalDateTime createdAt, List<PackageView> packages) { }
