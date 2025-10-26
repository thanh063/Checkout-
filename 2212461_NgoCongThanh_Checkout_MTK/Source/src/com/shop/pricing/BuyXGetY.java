package com.shop.pricing;
import com.shop.model.*;
public class BuyXGetY implements PricingStrategy {
  private final String sku; private final int x, y;
  public BuyXGetY(String sku, int x, int y){ this.sku=sku; this.x=x; this.y=y; }
  public int finalPrice(Cart cart){
    int subtotal = 0;
    for (CartItem it : cart.items()){
      if (it.product().sku().equals(sku)){
        int group = it.qty()/(x+y), rem = it.qty()%(x+y);
        int chargeQty = group*x + Math.min(rem, x);
        subtotal += chargeQty * it.product().unitPrice();
      } else subtotal += it.lineTotal();
    }
    return subtotal;
  }
  public String name(){ return "Buy"+x+"Get"+y+"("+sku+")"; }
}
