package com.portfolio.orders;

import java.time.LocalDateTime;

public record OrderEventView(Long actorId, String fromStatus, String toStatus, String note, LocalDateTime createdAt) { }
