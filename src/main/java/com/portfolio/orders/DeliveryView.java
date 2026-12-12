package com.portfolio.orders;

import java.time.LocalDateTime;

public record DeliveryView(String message, int deliveryNumber, LocalDateTime createdAt) { }
