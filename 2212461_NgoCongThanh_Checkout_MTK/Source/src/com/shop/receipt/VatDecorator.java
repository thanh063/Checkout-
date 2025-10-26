package com.shop.receipt;

import com.shop.model.Cart;
import com.shop.config.AppConfig;

/** Thêm dòng VAT (thông tin). Amount đã tính ở Checkout. */
public class VatDecorator extends ReceiptDecorator {
  public VatDecorator(Receipt w) { super(w); }

  @Override
  public String render(int amountVnd, Cart cart) {
    int vat = (int) Math.round(amountVnd * AppConfig.INSTANCE.vat());
    return super.render(amountVnd, cart)
         + "\nVAT: " + vat + " (" + (int)(AppConfig.INSTANCE.vat()*100) + "%)";
  }
}
