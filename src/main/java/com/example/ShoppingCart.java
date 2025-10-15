package com.example;

import java.util.HashMap;
import java.util.Map;

public class ShoppingCart {

    private Map<String, Item> items = new HashMap<>();

    public void addItem(String itemName, double itemPrice) {
        items.put(itemName, new Item(itemName, itemPrice, 1));
    }

    public void removeItem(String itemName) {
        items.remove(itemName);
    }

    public double calculateTotalPrice() {
        return items.values().stream()
                .mapToDouble(item -> item.getPrice() * item.getQuantity())
                .sum();
    }

    public void updateQuantity(String itemName, int quantity) {
        Item item = items.get(itemName);
        if (item != null) {
            item.setQuantity(quantity);
        }
    }

    public void applyDiscount(double discountRate) {
        for (Item item : items.values()) {
            double discountedPrice = item.getPrice() * (1 - discountRate);
            item.setPrice(discountedPrice);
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
