package com.portfolio.marketplace;

import java.math.BigDecimal;

public record PackageView(Long id, String name, String description, BigDecimal price,
                          int deliveryDays, int revisionLimit) { }
