package com.example;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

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

        cart.applyDiscount(0.1);

        double totalPrice = cart.calculateTotalPrice();

        assertThat(totalPrice).isEqualTo(135.0);
    }

    @Test
    void shouldThrowExceptionForInvalidItem() {
        assertThatThrownBy(() -> cart.addItem(null, 10.0))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Invalid item name or price");

        assertThatThrownBy(() -> cart.addItem("item1", -5.0))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Invalid item name or price");
    }

    @Test
    void shouldThrowExceptionWhenUpdatingInvalidQuantity() {
        cart.addItem("item1", 10.0);

        assertThatThrownBy(() -> cart.updateQuantity("item1", -1))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Quantity cannot be negative");

        assertThatThrownBy(() -> cart.updateQuantity("itemX", 1))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Item not in cart");
    }
}
