package com.portfolio.profile;

public record ProfileResponse(Long userId, String displayName, String bio, String country, String timezone) { }
