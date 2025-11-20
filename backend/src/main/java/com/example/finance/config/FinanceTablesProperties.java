package com.example.finance.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "finance.tables")
public class FinanceTablesProperties {
  private String income = "ingresos";
  private String expenses = "gastos";
  private String micro = "microgastos";

  public String getIncome() { return income; }
  public void setIncome(String income) { this.income = income; }
  public String getExpenses() { return expenses; }
  public void setExpenses(String expenses) { this.expenses = expenses; }
  public String getMicro() { return micro; }
  public void setMicro(String micro) { this.micro = micro; }
}

