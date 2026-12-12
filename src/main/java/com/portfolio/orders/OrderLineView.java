package com.portfolio.orders;

import java.math.BigDecimal;

public record OrderLineView(String serviceTitle, String packageName, BigDecimal price,
                            int deliveryDays, int revisionLimit) { }
