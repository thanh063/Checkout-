package com.shop.model;
public record CartItem(Product product, int qty) {
  public int lineTotal(){ return product.unitPrice() * qty; }
}
