package com.shop.app;

import com.shop.model.*;
import com.shop.pricing.*;
import com.shop.shipping.*;
import com.shop.receipt.*;   // nếu đã tạo phần Decorator

@SuppressWarnings("unused")
public class MainDemo {
  public static void main(String[] args) {
    Product a = new Product("A", "Shampoo", 70000);
    Product b = new Product("B", "Soap", 15000);

    Cart cart = new Cart();
    cart.add(new CartItem(a, 2));
    cart.add(new CartItem(b, 3));

    Checkout ck = new Checkout(new NoDiscount(), new FlatRate(30000));
    int total1 = ck.amount(cart, "HN");

    ck.setStrategy(new PercentOff(20));
    int total2 = ck.amount(cart, "HN");

    // Nếu CHƯA tạo receipt/* thì tạm comment 3 dòng dưới
    Receipt r = new QrDecorator(new ShippingDecorator(new VatDecorator(new BasicReceipt())));
    System.out.println("\n--- Receipt (NoDiscount) ---\n" + r.render(total1, cart));
    System.out.println("\n--- Receipt (PercentOff 20%) ---\n" + r.render(total2, cart));
  }
}
