package com.example;

import java.util.HashMap;
import java.util.Map;

public class ShoppingCart {

    private Map<String, Item> items = new HashMap<>();

    public void addItem(String itemName, double itemPrice) {
        items.put(itemName, new Item(itemName, itemPrice, 1));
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
    }
}
