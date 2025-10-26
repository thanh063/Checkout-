package com.shop.app;

import com.shop.model.*;
import com.shop.pricing.*;
import com.shop.shipping.*;
import com.shop.receipt.*;

public class GuiCheckoutService {
  private final Checkout checkout;
  private final Receipt receiptTemplate;

  public GuiCheckoutService() {
    this.checkout = new Checkout(new NoDiscount(), new FlatRate(30000));
    // Receipt: Basic -> +VAT -> +Ship -> +QR
    this.receiptTemplate = new QrDecorator(new ShippingDecorator(new VatDecorator(new BasicReceipt())));
  }

  public void setStrategy(PricingStrategy s){ checkout.setStrategy(s); }

  public int computeTotal(Cart cart, String region) {
    return checkout.amount(cart, region);
  }

  public String renderReceipt(int total, Cart cart) {
    return receiptTemplate.render(total, cart);
  }
}
