package com.shop.config;
public enum AppConfig {
  INSTANCE;
  private double vat = 0.10;     // 10%
  private int shippingFlat = 30000;
  public double vat(){ return vat; }
  public int shippingFlat(){ return shippingFlat; }
}
