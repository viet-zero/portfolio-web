package com.portfolio.reviews;

import com.portfolio.entity.User;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class ReviewController {
    private final ReviewService service;
    public ReviewController(ReviewService service){this.service=service;}

    @PostMapping("/api/orders/{orderId}/reviews")
    @ResponseStatus(HttpStatus.CREATED)
    public ReviewView create(@PathVariable Long orderId,@AuthenticationPrincipal User buyer,@Valid @RequestBody ReviewInput input) {
        return service.create(orderId,buyer,input);
    }
    @GetMapping("/api/orders/{orderId}/reviews/mine")
    public ResponseEntity<ReviewView> mine(@PathVariable Long orderId,@AuthenticationPrincipal User buyer) {
        ReviewView review=service.mine(orderId,buyer);
        return review==null?ResponseEntity.noContent().build():ResponseEntity.ok(review);
    }
    @GetMapping("/api/profiles/{userId}/reviews")
    public ReviewListView profileReviews(@PathVariable Long userId) { return service.forUser(userId); }
}
