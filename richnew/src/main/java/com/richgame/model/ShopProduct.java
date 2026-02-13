package com.richgame.model;

public class ShopProduct {
    private int id;
    private String name;
    private String description;
    private int price;
    private String type;
    private ProductEffect effect;

    public ShopProduct() {
    }

    public ShopProduct(int id, String name, String description, int price, String type, ProductEffect effect) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.price = price;
        this.type = type;
        this.effect = effect;
    }

    // Getters and Setters
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public int getPrice() {
        return price;
    }

    public void setPrice(int price) {
        this.price = price;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public ProductEffect getEffect() {
        return effect;
    }

    public void setEffect(ProductEffect effect) {
        this.effect = effect;
    }

    public static class ProductEffect {
        private String type;
        private int value;

        public ProductEffect() {
        }

        public ProductEffect(String type, int value) {
            this.type = type;
            this.value = value;
        }

        // Getters and Setters
        public String getType() {
            return type;
        }

        public void setType(String type) {
            this.type = type;
        }

        public int getValue() {
            return value;
        }

        public void setValue(int value) {
            this.value = value;
        }
    }
}
