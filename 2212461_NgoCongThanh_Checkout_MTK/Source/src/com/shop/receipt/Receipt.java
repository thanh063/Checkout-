package com.shop.receipt;

import com.shop.model.Cart;

/** Giao diện hóa đơn. Không thay đổi số tiền; chỉ render nội dung. */
public interface Receipt {
  String render(int amountVnd, Cart cart);
}
