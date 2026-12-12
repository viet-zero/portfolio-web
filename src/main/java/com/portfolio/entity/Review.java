package com.portfolio.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name="reviews",uniqueConstraints=@UniqueConstraint(name="uk_reviews_order",columnNames="order_id"))
public class Review {
    public enum Status { VISIBLE, HIDDEN }
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @OneToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="order_id",nullable=false)
    private MarketplaceOrder order;
    @ManyToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="reviewer_user_id",nullable=false)
    private User reviewer;
    @ManyToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="reviewed_user_id",nullable=false)
    private User reviewedUser;
    @Column(nullable=false) private int rating;
    @Column(nullable=false,columnDefinition="TEXT") private String comment;
    @Enumerated(EnumType.STRING) @Column(nullable=false,length=20) private Status status=Status.VISIBLE;
    @Column(name="created_at",nullable=false) private LocalDateTime createdAt;
    protected Review() { }
    public Review(MarketplaceOrder order,User reviewer,User reviewedUser,int rating,String comment){this.order=order;this.reviewer=reviewer;this.reviewedUser=reviewedUser;this.rating=rating;this.comment=comment;}
    @PrePersist void onCreate(){createdAt=LocalDateTime.now();}
    public Long getId(){return id;}
    public Long getOrderId(){return order.getId();}
    public Long getReviewerId(){return reviewer.getId();}
    public String getReviewerName(){return reviewer.getFullName();}
    public Long getReviewedUserId(){return reviewedUser.getId();}
    public int getRating(){return rating;}
    public String getComment(){return comment;}
    public Status getStatus(){return status;}
    public LocalDateTime getCreatedAt(){return createdAt;}
}
