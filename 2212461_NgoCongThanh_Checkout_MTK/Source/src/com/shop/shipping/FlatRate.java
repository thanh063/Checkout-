package com.shop.shipping;
import com.shop.model.Cart;
public class FlatRate implements ShippingPolicy {
  private final int fee; public FlatRate(int fee){ this.fee=fee; }
  public int cost(Cart c, String region){ return fee; }
}
