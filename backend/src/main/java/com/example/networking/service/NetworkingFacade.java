package com.example.networking.service;

import com.example.auth.SupabaseProperties;
import com.example.networking.config.NetworkingTablesProperties;
import com.example.networking.domain.Connection;
import com.example.networking.domain.ConnectionStatus;
import com.example.networking.domain.Profile;
import com.example.networking.domain.Role;
import com.example.networking.repository.SupabaseNetworkingRepository;

import java.util.List;
import java.util.UUID;

public class NetworkingFacade {
  private final SupabaseNetworkingRepository repo;

  public NetworkingFacade(SupabaseProperties props, NetworkingTablesProperties tables) {
    this.repo = new SupabaseNetworkingRepository(props, tables);
  }

  public Profile getOrCreateProfile(String userId) {
    Profile p = repo.getProfileByUser(userId);
    if (p != null) return p;
    Profile np = new Profile();
    np.setUserId(userId);
    np.setRole(Role.ENTREPRENEUR);
    np.setSkills(java.util.Collections.emptyList());
    np.setBio("");
    return repo.upsertProfile(np);
  }

  public Profile updateProfile(String userId, Role role, java.util.List<String> skills, String bio) {
    Profile p = new Profile();
    p.setUserId(userId);
    p.setRole(role);
    p.setSkills(skills);
    p.setBio(bio);
    return repo.upsertProfile(p);
  }

  public List<Connection> listConnections(String userId) {
    return repo.listConnections(userId);
  }

  public Connection requestConnection(String requesterUserId, String targetUserId, String message) {
    return repo.createConnection(requesterUserId, targetUserId, message);
  }

  public Connection acceptConnection(String userId, UUID id) {
    Connection c = repo.getConnectionById(id);
    if (c == null) throw new IllegalArgumentException("not_found");
    if (!userId.equals(c.getTargetUserId())) throw new IllegalArgumentException("forbidden");
    return repo.updateConnectionStatus(id, ConnectionStatus.ACCEPTED);
  }

  public Connection rejectConnection(String userId, UUID id) {
    Connection c = repo.getConnectionById(id);
    if (c == null) throw new IllegalArgumentException("not_found");
    if (!userId.equals(c.getTargetUserId())) throw new IllegalArgumentException("forbidden");
    return repo.updateConnectionStatus(id, ConnectionStatus.REJECTED);
  }
}
