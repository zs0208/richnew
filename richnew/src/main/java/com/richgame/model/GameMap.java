package com.richgame.model;

import java.util.List;

public class GameMap {
    private int id;
    private String name;
    private List<Cell> cells;

    public GameMap() {
    }

    public GameMap(int id, String name, List<Cell> cells) {
        this.id = id;
        this.name = name;
        this.cells = cells;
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

    public List<Cell> getCells() {
        return cells;
    }

    public void setCells(List<Cell> cells) {
        this.cells = cells;
    }

    public static class Cell {
        private int index;
        private String type; // start, land, item, random_event, jail
        private String name;
        private int price;
        private int baseRent;

        public Cell() {
        }

        public Cell(int index, String type, String name, int price, int baseRent) {
            this.index = index;
            this.type = type;
            this.name = name;
            this.price = price;
            this.baseRent = baseRent;
        }

        // Getters and Setters
        public int getIndex() {
            return index;
        }

        public void setIndex(int index) {
            this.index = index;
        }

        public String getType() {
            return type;
        }

        public void setType(String type) {
            this.type = type;
        }

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public int getPrice() {
            return price;
        }

        public void setPrice(int price) {
            this.price = price;
        }

        public int getBaseRent() {
            return baseRent;
        }

        public void setBaseRent(int baseRent) {
            this.baseRent = baseRent;
        }
    }
}
