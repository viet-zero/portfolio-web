package com.portfolio.orders;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class CreateOrderRequest {
    @NotNull private Long serviceId;
    @NotNull private Long packageId;
    @NotBlank @Size(max = 5000) private String requirements;
    public Long getServiceId() { return serviceId; }
    public Long getPackageId() { return packageId; }
    public String getRequirements() { return requirements; }
    public void setServiceId(Long value) { serviceId = value; }
    public void setPackageId(Long value) { packageId = value; }
    public void setRequirements(String value) { requirements = value; }
}
