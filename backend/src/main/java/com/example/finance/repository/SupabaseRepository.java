package com.example.finance.repository;

import com.example.auth.SupabaseProperties;
import com.example.finance.domain.Transaction;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class SupabaseRepository<T extends Transaction> implements TransactionRepository<T> {
  private final SupabaseProperties props;
  private final HttpClient httpClient = HttpClient.newHttpClient();
  private final String table;

  public SupabaseRepository(SupabaseProperties props, String table) {
    this.props = props;
    this.table = table;
  }

  @Override
  public T save(T t) {
    try {
      String json = toJson(t);
      HttpRequest req = HttpRequest.newBuilder()
        .uri(URI.create(props.getUrl() + "/rest/v1/" + table))
        .header("Content-Type", "application/json")
        .header("apikey", props.getAnonKey())
        .header("Authorization", "Bearer " + props.getServiceRoleKey())
        .header("Prefer", "return=representation")
        .POST(HttpRequest.BodyPublishers.ofString(json))
        .build();
      HttpResponse<String> res = httpClient.send(req, HttpResponse.BodyHandlers.ofString());
      if (res.statusCode() >= 200 && res.statusCode() < 300) {
        return t;
      }
      throw new RuntimeException("Supabase save failed: " + res.body());
    } catch (Exception e) {
      throw new RuntimeException(e);
    }
  }

  @Override
  public List<T> listByUser(String userId) {
    return query("user_id=eq." + encode(userId));
  }

  @Override
  public List<T> listByUserAndMonth(String userId, int year, int month) {
    String from = String.format("%04d-%02d-01", year, month);
    String to = String.format("%04d-%02d-28", year, month);
    return query("user_id=eq." + encode(userId) + "&date=gte." + from + "&date=lte." + to);
  }

  private List<T> query(String filter) {
    try {
      HttpRequest req = HttpRequest.newBuilder()
        .uri(URI.create(props.getUrl() + "/rest/v1/" + table + "?" + filter))
        .header("apikey", props.getAnonKey())
        .header("Authorization", "Bearer " + props.getServiceRoleKey())
        .build();
      HttpResponse<String> res = httpClient.send(req, HttpResponse.BodyHandlers.ofString());
      if (res.statusCode() >= 200 && res.statusCode() < 300) {
        return new ArrayList<>();
      }
      throw new RuntimeException("Supabase query failed: " + res.body());
    } catch (Exception e) {
      throw new RuntimeException(e);
    }
  }

  private String toJson(T t) {
    String date = t.getDate().format(DateTimeFormatter.ISO_DATE);
    StringBuilder sb = new StringBuilder();
    sb.append("{");
    sb.append("\"id\":\"").append(t.getId() == null ? "" : t.getId()).append("\",");
    sb.append("\"amount\":").append(t.getAmount()).append(",");
    sb.append("\"date\":\"").append(date).append("\",");
    sb.append("\"description\":\"").append(escape(t.getDescription())).append("\",");
    sb.append("\"user_id\":\"").append(escape(t.getUserId())).append("\"");
    sb.append("}");
    return sb.toString();
  }

  private String escape(String s) { return s == null ? "" : s.replace("\"","\\\""); }
  private String encode(String s) { return java.net.URLEncoder.encode(s, StandardCharsets.UTF_8); }
}
