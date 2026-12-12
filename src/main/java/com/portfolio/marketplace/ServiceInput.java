package com.portfolio.marketplace;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.List;

public class ServiceInput {
    @NotBlank @Size(max = 180)
    private String title;
    @NotBlank @Size(max = 5000)
    private String description;
    @NotNull private Long categoryId;
    @Min(1) private int deliveryDays;
    @NotNull @Size(min = 1, max = 3)
    private List<@Valid PackageInput> packages;

    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public Long getCategoryId() { return categoryId; }
    public int getDeliveryDays() { return deliveryDays; }
    public List<PackageInput> getPackages() { return packages; }
    public void setTitle(String value) { title = value; }
    public void setDescription(String value) { description = value; }
    public void setCategoryId(Long value) { categoryId = value; }
    public void setDeliveryDays(int value) { deliveryDays = value; }
    public void setPackages(List<PackageInput> value) { packages = value; }
}
