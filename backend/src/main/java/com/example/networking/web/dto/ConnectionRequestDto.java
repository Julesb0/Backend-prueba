package com.example.networking.web.dto;

import jakarta.validation.constraints.NotBlank;

public class ConnectionRequestDto {
  @NotBlank
  private String targetUserId;
  private String message;
  private String userEmail;

  public String getTargetUserId() { return targetUserId; }
  public void setTargetUserId(String targetUserId) { this.targetUserId = targetUserId; }
  public String getMessage() { return message; }
  public void setMessage(String message) { this.message = message; }
  public String getUserEmail() { return userEmail; }
  public void setUserEmail(String userEmail) { this.userEmail = userEmail; }
}
