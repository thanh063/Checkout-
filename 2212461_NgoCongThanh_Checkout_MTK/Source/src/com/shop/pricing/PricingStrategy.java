package com.shop.pricing;
import com.shop.model.Cart;
public interface PricingStrategy {
  int finalPrice(Cart cart);
  String name();
}
