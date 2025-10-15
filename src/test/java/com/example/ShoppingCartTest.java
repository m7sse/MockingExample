package com.example;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

public class ShoppingCartTest {

    private ShoppingCart cart;

    @BeforeEach
    void setUp() {
        cart = new ShoppingCart();
    }

    @Test
    void shouldAddItemToCart() {
        cart.addItem("item1", 10.0);
        assertThat(cart.getItems()).containsKey("item1");
    }

    @Test
    void shouldRemoveItemFromCart() {
        cart.addItem("item1", 10.0);
        cart.removeItem("item1");
        assertThat(cart.getItems()).doesNotContainKey("item1");
    }

    @Test
    void shouldCalculateTotalPrice() {
        cart.addItem("item1", 10.0);
        cart.addItem("item2", 15.0);

        double totalPrice = cart.calculateTotalPrice();

        assertThat(totalPrice).isEqualTo(25.0);
    }

    @Test
    void shouldUpdateItemQuantity() {
        cart.addItem("item1", 10.0);
        cart.updateQuantity("item1", 5);

        assertThat(cart.getItems().get("item1").getQuantity()).isEqualTo(5);
    }

    @Test
    void shouldApplyDiscountCorrectly() {
        cart.addItem("item1", 100.0);
        cart.addItem("item2", 50.0);

        cart.applyDiscount(0.1); // 10% rabatt

        double totalPrice = cart.calculateTotalPrice();

        assertThat(totalPrice).isEqualTo(135.0); // 100*0.9 + 50*0.9 = 90 + 45 = 135
    }
}
