package com.shop.receipt;

import com.shop.model.Cart;

/** Lớp bọc (Decorator) - ủy quyền cho wrappee trước rồi thêm thông tin. */
public abstract class ReceiptDecorator implements Receipt {
  protected final Receipt wrappee;
  protected ReceiptDecorator(Receipt wrappee) { this.wrappee = wrappee; }

  @Override
  public String render(int amountVnd, Cart cart) {
    return wrappee.render(amountVnd, cart);
  }
}
