package com.shop.receipt;

import com.shop.model.Cart;

/** Thêm mã thanh toán (minh họa). */
public class QrDecorator extends ReceiptDecorator {
  public QrDecorator(Receipt w) { super(w); }

  @Override
  public String render(int amountVnd, Cart cart) {
    return super.render(amountVnd, cart)
         + "\nQR: pay.shop/ORDER123";
  }
}
