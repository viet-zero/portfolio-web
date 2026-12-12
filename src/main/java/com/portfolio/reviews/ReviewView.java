package com.portfolio.reviews;

import java.time.LocalDateTime;

public record ReviewView(Long id,Long orderId,Long reviewerId,String reviewerName,Long reviewedUserId,
                         int rating,String comment,LocalDateTime createdAt) { }
