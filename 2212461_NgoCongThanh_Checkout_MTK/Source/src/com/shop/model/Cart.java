package com.shop.model;
import java.util.*;
public class Cart {
  private final List<CartItem> items = new ArrayList<>();
  public void add(CartItem it){ items.add(it); }
  public List<CartItem> items(){ return items; }
  public int subTotal(){ return items.stream().mapToInt(CartItem::lineTotal).sum(); }
}
