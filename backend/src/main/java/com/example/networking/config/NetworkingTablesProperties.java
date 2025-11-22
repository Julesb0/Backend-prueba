package com.example.networking.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@ConfigurationProperties(prefix = "networking.tables")
public class NetworkingTablesProperties {
  private String profiles;
  private String connections;
  private String userColumn;

  public String getProfiles() { return profiles; }
  public void setProfiles(String profiles) { this.profiles = profiles; }
  public String getConnections() { return connections; }
  public void setConnections(String connections) { this.connections = connections; }
  public String getUserColumn() { return userColumn; }
  public void setUserColumn(String userColumn) { this.userColumn = userColumn; }
}
