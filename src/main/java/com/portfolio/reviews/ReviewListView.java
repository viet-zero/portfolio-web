package com.portfolio.reviews;

import java.util.List;

public record ReviewListView(Long userId,double averageRating,long reviewCount,List<ReviewView> reviews) { }
