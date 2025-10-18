package com.example;

import java.util.HashMap;
import java.util.Map;

public class ShoppingCart {

    private Map<String, Item> items = new HashMap<>();

    public void addItem(String itemName, double price) {
        if (itemName == null || price < 0) {
            throw new IllegalArgumentException("Invalid item name or price");
        }
        items.put(itemName, new Item(itemName, price, 1));
    }

    public void removeItem(String itemName) {
        if (itemName == null) {
            throw new IllegalArgumentException("Item name cannot be null");
        }
        if (!items.containsKey(itemName)) {
            throw new IllegalArgumentException("Item not in cart");
        }
        items.remove(itemName);
    }

    public void updateQuantity(String itemName, int quantity) {
        if (itemName == null) {
            throw new IllegalArgumentException("Item name cannot be null");
        }
        if (!items.containsKey(itemName)) {
            throw new IllegalArgumentException("Item not in cart");
        }
        if (quantity < 0) {
            throw new IllegalArgumentException("Quantity cannot be negative");
        }
        if (quantity == 0) {
            items.remove(itemName);
        } else {
            Item item = items.get(itemName);
            item.setQuantity(quantity);
        }
    }

    public void applyDiscount(double discountRate) {
        if (discountRate < 0 || discountRate > 1) {
            throw new IllegalArgumentException("Invalid discount rate");
        }
        for (Item item : items.values()) {
            item.setPrice(item.getPrice() * (1 - discountRate));
        }
    }

    public double calculateTotalPrice() {
        return items.values().stream()
                .mapToDouble(item -> item.getPrice() * item.getQuantity())
                .sum();
    }

    public Map<String, Item> getItems() {
        return items;
    }

    public int getItemQuantity(String itemName) {
        if (!items.containsKey(itemName)) return 0;
        return items.get(itemName).getQuantity();
    }

    public static class Item {
        private final String name;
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

        public void setPrice(double price) { this.price = price; }
        public void setQuantity(int quantity) { this.quantity = quantity; }
    }
}
