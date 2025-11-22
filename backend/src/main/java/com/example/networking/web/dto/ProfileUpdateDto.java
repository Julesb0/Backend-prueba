package com.example.networking.web.dto;

import com.example.networking.domain.Role;
import jakarta.validation.constraints.NotNull;
import java.util.List;

public class ProfileUpdateDto {
  @NotNull
  private Role role;
  private List<String> skills;
  private String bio;
  private String userEmail;

  public Role getRole() { return role; }
  public void setRole(Role role) { this.role = role; }
  public List<String> getSkills() { return skills; }
  public void setSkills(List<String> skills) { this.skills = skills; }
  public String getBio() { return bio; }
  public void setBio(String bio) { this.bio = bio; }
  public String getUserEmail() { return userEmail; }
  public void setUserEmail(String userEmail) { this.userEmail = userEmail; }
}
