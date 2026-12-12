package com.portfolio.reviews;

import com.portfolio.entity.MarketplaceOrder;
import com.portfolio.entity.Review;
import com.portfolio.entity.User;
import com.portfolio.repository.MarketplaceOrderRepository;
import com.portfolio.repository.ReviewRepository;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class ReviewService {
    private final ReviewRepository reviews;
    private final MarketplaceOrderRepository orders;
    public ReviewService(ReviewRepository reviews,MarketplaceOrderRepository orders){this.reviews=reviews;this.orders=orders;}

    @Transactional
    public ReviewView create(Long orderId,User buyer,ReviewInput input) {
        MarketplaceOrder order=visibleOrder(orderId,buyer);
        if(!order.getBuyer().getId().equals(buyer.getId())) throw new ResponseStatusException(HttpStatus.FORBIDDEN,"Chỉ khách đặt đơn mới được đánh giá");
        if(order.getStatus()!=MarketplaceOrder.Status.COMPLETED) throw new ResponseStatusException(HttpStatus.CONFLICT,"Chỉ đánh giá được đơn đã hoàn tất");
        if(reviews.existsByOrder_Id(orderId)) throw new ResponseStatusException(HttpStatus.CONFLICT,"Đơn này đã có đánh giá");
        Review review=reviews.save(new Review(order,buyer,order.getSeller(),input.getRating(),input.getComment().trim()));
        return view(review);
    }

    @Transactional(readOnly=true)
    public ReviewView mine(Long orderId,User buyer) {
        MarketplaceOrder order=visibleOrder(orderId,buyer);
        if(!order.getBuyer().getId().equals(buyer.getId())) throw new ResponseStatusException(HttpStatus.FORBIDDEN,"Chỉ khách đặt đơn mới xem được đánh giá của mình");
        return reviews.findByOrder_IdAndReviewer_Id(orderId,buyer.getId()).map(this::view).orElse(null);
    }

    @Transactional(readOnly=true)
    public ReviewListView forUser(Long userId) {
        List<ReviewView> list=reviews.findByReviewedUser_IdAndStatusOrderByCreatedAtDesc(userId,Review.Status.VISIBLE)
            .stream().map(this::view).toList();
        long count=reviews.countByReviewedUser_IdAndStatus(userId,Review.Status.VISIBLE);
        double average=reviews.averageRating(userId,Review.Status.VISIBLE);
        return new ReviewListView(userId,average,count,list);
    }

    private MarketplaceOrder visibleOrder(Long orderId,User user) {
        return orders.findVisibleToUser(orderId,user.getId())
            .orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Không tìm thấy đơn hàng"));
    }
    private ReviewView view(Review review) {
        return new ReviewView(review.getId(),review.getOrderId(),review.getReviewerId(),review.getReviewerName(),
            review.getReviewedUserId(),review.getRating(),review.getComment(),review.getCreatedAt());
    }
}
