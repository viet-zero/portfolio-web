package com.portfolio.reviews;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class ReviewInput {
    @Min(1) @Max(5) private int rating;
    @NotBlank @Size(max=2000) private String comment;
    public int getRating(){return rating;}
    public String getComment(){return comment;}
    public void setRating(int value){rating=value;}
    public void setComment(String value){comment=value;}
}
