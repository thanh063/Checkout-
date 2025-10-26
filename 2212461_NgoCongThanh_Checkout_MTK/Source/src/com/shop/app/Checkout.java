package com.shop.app;
import com.shop.config.AppConfig;
import com.shop.config.AppLogger;
import com.shop.model.Cart;
import com.shop.pricing.PricingStrategy;
import com.shop.shipping.ShippingPolicy;

public class Checkout {
  private PricingStrategy strategy;
  private ShippingPolicy shipping;

  public Checkout(PricingStrategy s, ShippingPolicy sp) {
    this.strategy = s; this.shipping = sp;
  }
  public void setStrategy(PricingStrategy s){ this.strategy = s; }

  public int amount(Cart cart, String region){
    int base = strategy.finalPrice(cart);
    int vat  = (int)Math.round(base * AppConfig.INSTANCE.vat());
    int ship = shipping.cost(cart, region);
    int total = base + vat + ship;
    AppLogger.get().info("base="+base+" vat="+vat+" ship="+ship+" total="+total);
    return total;
  }
}
