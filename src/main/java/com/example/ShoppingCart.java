package com.example;

import java.util.HashMap;
import java.util.Map;

public class ShoppingCart {

    private Map<String, Item> items = new HashMap<>();

    public void addItem(String itemName, double itemPrice) {
        if (itemName == null || itemPrice < 0) {
            throw new IllegalArgumentException("Invalid item name or price");
        }
        items.put(itemName, new Item(itemName, itemPrice, 1));
    }

    public void removeItem(String itemName) {
        if (itemName == null) {
            throw new IllegalArgumentException("Item name cannot be null");
        }
        items.remove(itemName);
    }

    public double calculateTotalPrice() {
        return items.values().stream()
                .mapToDouble(item -> item.getPrice() * item.getQuantity())
                .sum();
    }

    public void updateQuantity(String itemName, int quantity) {
        if (itemName == null) {
            throw new IllegalArgumentException("Item name cannot be null");
        }
        if (quantity < 0) {
            throw new IllegalArgumentException("Quantity cannot be negative");
        }
        Item item = items.get(itemName);
        if (item == null) {
            throw new IllegalArgumentException("Item not in cart");
        }
        if (quantity == 0) {
            items.remove(itemName);
        } else {
            item.setQuantity(quantity);
        }
    }

    public void applyDiscount(double discountRate) {
        for (Item item : items.values()) {
            item.setPrice(item.getPrice() * (1 - discountRate));
        }
    }

    public Map<String, Item> getItems() {
        return items;
    }

    public static class Item {
        private String name;
        private double price;
        private int quantity;

        public Item(String name, double price, int quantity) {
            this.name = name;
            this.price = price;
            this.quantity = quantity;
        }

        public String getName() { return name; }
        public double getPrice() { return price; }
        public int getQuantity() { return quantity; }

        public void setQuantity(int quantity) { this.quantity = quantity; }
        public void setPrice(double price) { this.price = price; }
    }
}
