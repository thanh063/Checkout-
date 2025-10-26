package com.shop.shipping;
import com.shop.model.Cart;
public interface ShippingPolicy { int cost(Cart cart, String region); }
