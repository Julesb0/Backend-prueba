package com.example.networking.domain;

import jakarta.persistence.*;
import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@Table(name = "connections")
public class Connection {
  @Id
  @Column(name = "id")
  private UUID id;

  @Column(name = "requester_user_id", nullable = false)
  private String requesterUserId;

  @Column(name = "target_user_id", nullable = false)
  private String targetUserId;

  @Enumerated(EnumType.STRING)
  @Column(name = "status", nullable = false)
  private ConnectionStatus status;

  @Column(name = "message")
  private String message;

  @Column(name = "created_at")
  private OffsetDateTime createdAt;

  @Column(name = "updated_at")
  private OffsetDateTime updatedAt;

  public UUID getId() { return id; }
  public void setId(UUID id) { this.id = id; }
  public String getRequesterUserId() { return requesterUserId; }
  public void setRequesterUserId(String requesterUserId) { this.requesterUserId = requesterUserId; }
  public String getTargetUserId() { return targetUserId; }
  public void setTargetUserId(String targetUserId) { this.targetUserId = targetUserId; }
  public ConnectionStatus getStatus() { return status; }
  public void setStatus(ConnectionStatus status) { this.status = status; }
  public String getMessage() { return message; }
  public void setMessage(String message) { this.message = message; }
  public OffsetDateTime getCreatedAt() { return createdAt; }
  public void setCreatedAt(OffsetDateTime createdAt) { this.createdAt = createdAt; }
  public OffsetDateTime getUpdatedAt() { return updatedAt; }
  public void setUpdatedAt(OffsetDateTime updatedAt) { this.updatedAt = updatedAt; }
}
