package com.example.networking.domain;

import jakarta.persistence.*;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "profiles")
public class Profile {
  @Id
  @Column(name = "id")
  private UUID id;

  @Column(name = "user_id", nullable = false, unique = true)
  private String userId;

  @Enumerated(EnumType.STRING)
  @Column(name = "role", nullable = false)
  private Role role;

  @Column(name = "skills")
  private List<String> skills;

  @Column(name = "bio")
  private String bio;

  @Column(name = "created_at")
  private OffsetDateTime createdAt;

  @Column(name = "updated_at")
  private OffsetDateTime updatedAt;

  public UUID getId() { return id; }
  public void setId(UUID id) { this.id = id; }
  public String getUserId() { return userId; }
  public void setUserId(String userId) { this.userId = userId; }
  public Role getRole() { return role; }
  public void setRole(Role role) { this.role = role; }
  public List<String> getSkills() { return skills; }
  public void setSkills(List<String> skills) { this.skills = skills; }
  public String getBio() { return bio; }
  public void setBio(String bio) { this.bio = bio; }
  public OffsetDateTime getCreatedAt() { return createdAt; }
  public void setCreatedAt(OffsetDateTime createdAt) { this.createdAt = createdAt; }
  public OffsetDateTime getUpdatedAt() { return updatedAt; }
  public void setUpdatedAt(OffsetDateTime updatedAt) { this.updatedAt = updatedAt; }
}
