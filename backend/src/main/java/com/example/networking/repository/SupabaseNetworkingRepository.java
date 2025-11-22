package com.example.networking.repository;

import com.example.auth.SupabaseProperties;
import com.example.networking.config.NetworkingTablesProperties;
import com.example.networking.domain.Connection;
import com.example.networking.domain.ConnectionStatus;
import com.example.networking.domain.Profile;
import com.fasterxml.jackson.databind.JsonNode;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.*;

public class SupabaseNetworkingRepository {
  private final SupabaseProperties props;
  private final NetworkingTablesProperties tables;
  private final HttpClient http = HttpClient.newHttpClient();
  private final com.fasterxml.jackson.databind.ObjectMapper mapper = new com.fasterxml.jackson.databind.ObjectMapper();

  public SupabaseNetworkingRepository(SupabaseProperties props, NetworkingTablesProperties tables) {
    this.props = props;
    this.tables = tables;
  }

  public Profile getProfileByUser(String userId) {
    try {
      HttpRequest req = HttpRequest.newBuilder()
        .uri(URI.create(props.getUrl() + "/rest/v1/" + tables.getProfiles() + "?" + tables.getUserColumn() + "=eq." + encode(userId) + "&limit=1"))
        .header("apikey", apiKey())
        .header("Authorization", "Bearer " + apiKey())
        .build();
      HttpResponse<String> res = http.send(req, HttpResponse.BodyHandlers.ofString());
      if (res.statusCode() >= 200 && res.statusCode() < 300) {
        JsonNode arr = mapper.readTree(res.body());
        if (arr.isArray() && arr.size() > 0) return toProfile(arr.get(0));
        return null;
      }
      throw new RuntimeException("query failed" + res.body());
    } catch (Exception e) { throw new RuntimeException(e); }
  }

  public Profile upsertProfile(Profile p) {
    try {
      if (p.getId() == null) p.setId(java.util.UUID.randomUUID());
      String json = profileJson(p);
      String url = props.getUrl() + "/rest/v1/" + tables.getProfiles() + "?on_conflict=" + tables.getUserColumn();
      HttpRequest req = HttpRequest.newBuilder()
        .uri(URI.create(url))
        .header("Content-Type", "application/json")
        .header("apikey", apiKey())
        .header("Authorization", "Bearer " + apiKey())
        .header("Prefer", "resolution=merge-duplicates,return=representation")
        .POST(HttpRequest.BodyPublishers.ofString("[" + json + "]", StandardCharsets.UTF_8))
        .build();
      HttpResponse<String> res = http.send(req, HttpResponse.BodyHandlers.ofString());
      if (res.statusCode() >= 200 && res.statusCode() < 300) {
        JsonNode arr = mapper.readTree(res.body());
        if (arr.isArray() && arr.size() > 0) return toProfile(arr.get(0));
        return p;
      }
      throw new RuntimeException("upsert failed" + res.body());
    } catch (Exception e) { throw new RuntimeException(e); }
  }

  public List<Connection> listConnections(String userId) {
    try {
      String filter = "or=(" + "requester_user_id.eq." + encode(userId) + "," + "target_user_id.eq." + encode(userId) + ")";
      HttpRequest req = HttpRequest.newBuilder()
        .uri(URI.create(props.getUrl() + "/rest/v1/" + tables.getConnections() + "?" + filter))
        .header("apikey", apiKey())
        .header("Authorization", "Bearer " + apiKey())
        .build();
      HttpResponse<String> res = http.send(req, HttpResponse.BodyHandlers.ofString());
      if (res.statusCode() >= 200 && res.statusCode() < 300) {
        List<Connection> list = new ArrayList<>();
        JsonNode arr = mapper.readTree(res.body());
        if (arr.isArray()) {
          for (JsonNode n : arr) list.add(toConnection(n));
        }
        return list;
      }
      throw new RuntimeException("query failed" + res.body());
    } catch (Exception e) { throw new RuntimeException(e); }
  }

  public Connection createConnection(String requester, String target, String message) {
    try {
      Connection c = new Connection();
      c.setId(java.util.UUID.randomUUID());
      c.setRequesterUserId(requester);
      c.setTargetUserId(target);
      c.setStatus(ConnectionStatus.PENDING);
      c.setMessage(message);
      String json = connectionJson(c);
      HttpRequest req = HttpRequest.newBuilder()
        .uri(URI.create(props.getUrl() + "/rest/v1/" + tables.getConnections()))
        .header("Content-Type", "application/json")
        .header("apikey", apiKey())
        .header("Authorization", "Bearer " + apiKey())
        .header("Prefer", "return=representation")
        .POST(HttpRequest.BodyPublishers.ofString(json, StandardCharsets.UTF_8))
        .build();
      HttpResponse<String> res = http.send(req, HttpResponse.BodyHandlers.ofString());
      if (res.statusCode() >= 200 && res.statusCode() < 300) {
        JsonNode arr = mapper.readTree(res.body());
        if (arr.isArray() && arr.size() > 0) return toConnection(arr.get(0));
        return c;
      }
      throw new RuntimeException("create failed" + res.body());
    } catch (Exception e) { throw new RuntimeException(e); }
  }

  public Connection getConnectionById(java.util.UUID id) {
    try {
      HttpRequest req = HttpRequest.newBuilder()
        .uri(URI.create(props.getUrl() + "/rest/v1/" + tables.getConnections() + "?id=eq." + id))
        .header("apikey", apiKey())
        .header("Authorization", "Bearer " + apiKey())
        .build();
      HttpResponse<String> res = http.send(req, HttpResponse.BodyHandlers.ofString());
      if (res.statusCode() >= 200 && res.statusCode() < 300) {
        JsonNode arr = mapper.readTree(res.body());
        if (arr.isArray() && arr.size() > 0) return toConnection(arr.get(0));
        return null;
      }
      throw new RuntimeException("query failed" + res.body());
    } catch (Exception e) { throw new RuntimeException(e); }
  }

  public Connection updateConnectionStatus(java.util.UUID id, ConnectionStatus status) {
    try {
      String json = "{\"status\":\"" + status.name().toLowerCase() + "\"}";
      HttpRequest req = HttpRequest.newBuilder()
        .uri(URI.create(props.getUrl() + "/rest/v1/" + tables.getConnections() + "?id=eq." + id))
        .header("Content-Type", "application/json")
        .header("apikey", apiKey())
        .header("Authorization", "Bearer " + apiKey())
        .header("Prefer", "return=representation")
        .method("PATCH", HttpRequest.BodyPublishers.ofString(json, StandardCharsets.UTF_8))
        .build();
      HttpResponse<String> res = http.send(req, HttpResponse.BodyHandlers.ofString());
      if (res.statusCode() >= 200 && res.statusCode() < 300) {
        JsonNode arr = mapper.readTree(res.body());
        if (arr.isArray() && arr.size() > 0) return toConnection(arr.get(0));
        return null;
      }
      throw new RuntimeException("update failed" + res.body());
    } catch (Exception e) { throw new RuntimeException(e); }
  }

  private String apiKey() { return (props.getServiceRoleKey() != null && !props.getServiceRoleKey().isBlank()) ? props.getServiceRoleKey() : props.getAnonKey(); }
  private String encode(String s) { return java.net.URLEncoder.encode(s, StandardCharsets.UTF_8); }

  private Profile toProfile(JsonNode n) {
    Profile p = new Profile();
    if (n.get("id") != null) p.setId(java.util.UUID.fromString(n.get("id").asText()));
    if (n.get("user_id") != null) p.setUserId(n.get("user_id").asText());
    if (n.get("role") != null) p.setRole(parseRole(n.get("role").asText()));
    if (n.get("skills") != null && n.get("skills").isArray()) {
      java.util.List<String> skills = new java.util.ArrayList<>();
      for (JsonNode it : n.get("skills")) skills.add(it.asText());
      p.setSkills(skills);
    }
    if (n.get("bio") != null) p.setBio(n.get("bio").asText());
    return p;
  }

  private Connection toConnection(JsonNode n) {
    Connection c = new Connection();
    if (n.get("id") != null) c.setId(java.util.UUID.fromString(n.get("id").asText()));
    if (n.get("requester_user_id") != null) c.setRequesterUserId(n.get("requester_user_id").asText());
    if (n.get("target_user_id") != null) c.setTargetUserId(n.get("target_user_id").asText());
    if (n.get("status") != null) c.setStatus(parseStatus(n.get("status").asText()));
    if (n.get("message") != null) c.setMessage(n.get("message").asText());
    return c;
  }

  private String profileJson(Profile p) {
    StringBuilder sb = new StringBuilder();
    sb.append("{");
    sb.append("\"id\":\"").append(p.getId()).append("\",");
    sb.append("\"user_id\":\"").append(escape(p.getUserId())).append("\",");
    sb.append("\"role\":\"").append(p.getRole() == null ? "entrepreneur" : p.getRole().name().toLowerCase()).append("\",");
    sb.append("\"skills\":").append(toArray(p.getSkills())).append(",");
    sb.append("\"bio\":\"").append(escape(p.getBio())).append("\"");
    sb.append("}");
    return sb.toString();
  }

  private String connectionJson(Connection c) {
    StringBuilder sb = new StringBuilder();
    sb.append("{");
    sb.append("\"id\":\"").append(c.getId()).append("\",");
    sb.append("\"requester_user_id\":\"").append(escape(c.getRequesterUserId())).append("\",");
    sb.append("\"target_user_id\":\"").append(escape(c.getTargetUserId())).append("\",");
    sb.append("\"status\":\"").append(c.getStatus() == null ? "pending" : c.getStatus().name().toLowerCase()).append("\",");
    sb.append("\"message\":\"").append(escape(c.getMessage())).append("\"");
    sb.append("}");
    return sb.toString();
  }

  private String toArray(List<String> list) {
    if (list == null || list.isEmpty()) return "[]";
    StringBuilder sb = new StringBuilder("[");
    for (int i = 0; i < list.size(); i++) {
      if (i > 0) sb.append(',');
      sb.append("\"").append(escape(list.get(i))).append("\"");
    }
    sb.append(']');
    return sb.toString();
  }

  private String escape(String s) { return s == null ? "" : s.replace("\"", "\\\""); }
  private com.example.networking.domain.Role parseRole(String s) {
    if (s == null) return com.example.networking.domain.Role.ENTREPRENEUR;
    String t = s.toUpperCase();
    return switch (t) {
      case "MENTOR" -> com.example.networking.domain.Role.MENTOR;
      case "INVESTOR" -> com.example.networking.domain.Role.INVESTOR;
      default -> com.example.networking.domain.Role.ENTREPRENEUR;
    };
  }
  private ConnectionStatus parseStatus(String s) {
    if (s == null) return ConnectionStatus.PENDING;
    String t = s.toUpperCase();
    return switch (t) {
      case "ACCEPTED" -> ConnectionStatus.ACCEPTED;
      case "REJECTED" -> ConnectionStatus.REJECTED;
      default -> ConnectionStatus.PENDING;
    };
  }
}
