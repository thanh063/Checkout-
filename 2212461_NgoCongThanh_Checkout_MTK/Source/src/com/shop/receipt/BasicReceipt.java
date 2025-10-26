package com.shop.receipt;

import com.shop.model.Cart;
import com.shop.model.CartItem;

/** Hóa đơn cơ bản: liệt kê dòng hàng + subtotal + amount (do Checkout tính). */
public class BasicReceipt implements Receipt {
  @Override
  public String render(int amountVnd, Cart cart) {
    StringBuilder sb = new StringBuilder("RECEIPT\n");
    for (CartItem it : cart.items()) {
      sb.append("- ").append(it.product().name())
        .append(" x").append(it.qty())
        .append(" = ").append(it.lineTotal()).append("\n");
    }
    sb.append("Subtotal: ").append(cart.subTotal())
      .append("\nAmount: ").append(amountVnd);
    return sb.toString();
  }
}
