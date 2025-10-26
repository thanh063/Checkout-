package com.shop.receipt;

import com.shop.model.Cart;
import com.shop.config.AppConfig;

/** Thêm dòng phí vận chuyển cố định (thông tin). */
public class ShippingDecorator extends ReceiptDecorator {
  public ShippingDecorator(Receipt w) { super(w); }

  @Override
  public String render(int amountVnd, Cart cart) {
    return super.render(amountVnd, cart)
         + "\nShipping: " + AppConfig.INSTANCE.shippingFlat();
  }
}
