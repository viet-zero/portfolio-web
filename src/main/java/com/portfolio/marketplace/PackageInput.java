package com.portfolio.marketplace;

import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;

public class PackageInput {
    @NotBlank @Size(max = 80)
    private String name;
    @Size(max = 2000)
    private String description;
    @NotNull @DecimalMin(value = "0.01") @Digits(integer = 10, fraction = 2)
    private BigDecimal price;
    @Min(1) private int deliveryDays;
    @Min(0) private int revisionLimit;

    public String getName() { return name; }
    public String getDescription() { return description; }
    public BigDecimal getPrice() { return price; }
    public int getDeliveryDays() { return deliveryDays; }
    public int getRevisionLimit() { return revisionLimit; }
    public void setName(String value) { name = value; }
    public void setDescription(String value) { description = value; }
    public void setPrice(BigDecimal value) { price = value; }
    public void setDeliveryDays(int value) { deliveryDays = value; }
    public void setRevisionLimit(int value) { revisionLimit = value; }
}
