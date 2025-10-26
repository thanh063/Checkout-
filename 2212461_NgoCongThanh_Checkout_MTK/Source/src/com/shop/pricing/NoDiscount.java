package com.shop.pricing;
import com.shop.model.Cart;
public class NoDiscount implements PricingStrategy {
  public int finalPrice(Cart cart){ return cart.subTotal(); }
  public String name(){ return "NoDiscount"; }
}
