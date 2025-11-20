package com.example.auth;

import io.github.cdimascio.dotenv.Dotenv;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

@SpringBootApplication(scanBasePackages = {"com.example.auth", "com.example.finance"})
@EnableConfigurationProperties({SupabaseProperties.class, com.example.auth.security.JwtProperties.class, com.example.finance.config.FinanceTablesProperties.class})
public class Application {
  public static void main(String[] args) {
    Dotenv dotenv = Dotenv.configure().ignoreIfMissing().load();
    setPropIfMissing(dotenv, "SUPABASE_URL");
    setPropIfMissing(dotenv, "SUPABASE_ANON_KEY");
    setPropIfMissing(dotenv, "SUPABASE_SERVICE_ROLE");
    setPropIfMissing(dotenv, "JWT_SECRET");
    setPropIfMissing(dotenv, "JWT_EXP_MINUTES");
    SpringApplication.run(Application.class, args);
  }

  private static void setPropIfMissing(Dotenv dotenv, String key) {
    String val = dotenv.get(key);
    if (val != null && System.getenv(key) == null && System.getProperty(key) == null) {
      System.setProperty(key, val);
    }
  }
}
