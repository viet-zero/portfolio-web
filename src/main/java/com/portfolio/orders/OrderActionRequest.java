package com.portfolio.orders;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class OrderActionRequest {
    @NotBlank @Size(max = 1000) private String message;
    public String getMessage() { return message; }
    public void setMessage(String value) { message = value; }
}
