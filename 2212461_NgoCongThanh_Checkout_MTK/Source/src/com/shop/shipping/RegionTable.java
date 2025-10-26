package com.shop.shipping;
import com.shop.model.Cart;
import java.util.*;
public class RegionTable implements ShippingPolicy {
  private final Map<String,Integer> table = new HashMap<>();
  public void put(String region, int fee){ table.put(region, fee); }
  public int cost(Cart c, String region){ return table.getOrDefault(region, 40000); }
}
