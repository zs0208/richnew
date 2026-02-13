package com.richgame.model;

import java.util.List;
import java.util.Set;

public class User {
    private String username;
    private String password;
    private int diamonds;
    private int points;
    private Set<Integer> unlockedCharacters;
    private List<Integer> inventory;
    private int immunityCount;

    public User() {
    }

    public User(String username, String password) {
        this.username = username;
        this.password = password;
        this.diamonds = 10; // 初始赠送10钻石
        this.points = 0;
        this.unlockedCharacters = new java.util.HashSet<>();
        this.inventory = new java.util.ArrayList<>();
        this.immunityCount = 0;
    }

    // Getters and Setters
    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public int getDiamonds() {
        return diamonds;
    }

    public void setDiamonds(int diamonds) {
        this.diamonds = diamonds;
    }

    public int getPoints() {
        return points;
    }

    public void setPoints(int points) {
        this.points = points;
    }

    public Set<Integer> getUnlockedCharacters() {
        return unlockedCharacters;
    }

    public void setUnlockedCharacters(Set<Integer> unlockedCharacters) {
        this.unlockedCharacters = unlockedCharacters;
    }

    public List<Integer> getInventory() {
        return inventory;
    }

    public void setInventory(List<Integer> inventory) {
        this.inventory = inventory;
    }

    public int getImmunityCount() {
        return immunityCount;
    }

    public void setImmunityCount(int immunityCount) {
        this.immunityCount = immunityCount;
    }
}
