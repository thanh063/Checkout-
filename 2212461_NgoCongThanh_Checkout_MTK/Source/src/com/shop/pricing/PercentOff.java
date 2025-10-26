package com.shop.pricing;
import com.shop.model.Cart;
public class PercentOff implements PricingStrategy {
  private final int percent;
  public PercentOff(int p){ this.percent = p; }
  public int finalPrice(Cart cart){ return (int)Math.round(cart.subTotal() * (100-percent)/100.0); }
  public String name(){ return "PercentOff("+percent+"%)"; }
}
