package com.portfolio.profile;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class ProfileUpdateRequest {
    @NotBlank(message = "Tên hiển thị không được để trống")
    @Size(max = 100, message = "Tên hiển thị tối đa 100 ký tự")
    private String displayName;

    @Size(max = 2000, message = "Giới thiệu tối đa 2000 ký tự")
    private String bio;

    @Size(max = 80, message = "Quốc gia tối đa 80 ký tự")
    private String country;

    @Size(max = 80, message = "Múi giờ tối đa 80 ký tự")
    private String timezone;

    public String getDisplayName() { return displayName; }
    public String getBio() { return bio; }
    public String getCountry() { return country; }
    public String getTimezone() { return timezone; }
    public void setDisplayName(String displayName) { this.displayName = displayName; }
    public void setBio(String bio) { this.bio = bio; }
    public void setCountry(String country) { this.country = country; }
    public void setTimezone(String timezone) { this.timezone = timezone; }
}
