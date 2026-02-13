package com.richgame.model;

import java.util.*;

public class GamePlayer {
    private String username;
    private Character character;
    private int position;
    private int money;
    private int skillCd;
    private List<Item> items;
    private List<LandOwnership> lands;
    private boolean isOnline;
    private boolean isInJail;
    private int jailTurns;
    private boolean isBankrupt;
    private boolean hasImmunity;
    private boolean hasSurrendered;

    public GamePlayer() {
        this.items = new ArrayList<>();
        this.lands = new ArrayList<>();
    }

    public GamePlayer(String username) {
        this.username = username;
        this.position = 0;
        this.skillCd = 0;
        this.items = new ArrayList<>();
        this.lands = new ArrayList<>();
        this.isOnline = true;
        this.isInJail = false;
        this.jailTurns = 0;
        this.isBankrupt = false;
        this.hasImmunity = false;
        this.hasSurrendered = false;
    }

    // Getters and Setters
    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public Character getCharacter() {
        return character;
    }

    public void setCharacter(Character character) {
        this.character = character;
    }

    public int getPosition() {
        return position;
    }

    public void setPosition(int position) {
        this.position = position;
    }

    public int getMoney() {
        return money;
    }

    public void setMoney(int money) {
        this.money = money;
    }

    public int getSkillCd() {
        return skillCd;
    }

    public void setSkillCd(int skillCd) {
        this.skillCd = skillCd;
    }

    public List<Item> getItems() {
        return items;
    }

    public void setItems(List<Item> items) {
        this.items = items;
    }

    public List<LandOwnership> getLands() {
        return lands;
    }

    public void setLands(List<LandOwnership> lands) {
        this.lands = lands;
    }

    public boolean isOnline() {
        return isOnline;
    }

    public void setOnline(boolean online) {
        isOnline = online;
    }

    public boolean isInJail() {
        return isInJail;
    }

    public void setInJail(boolean inJail) {
        isInJail = inJail;
    }

    public int getJailTurns() {
        return jailTurns;
    }

    public void setJailTurns(int jailTurns) {
        this.jailTurns = jailTurns;
    }

    public boolean isBankrupt() {
        return isBankrupt;
    }

    public void setIsBankrupt(boolean bankrupt) {
        isBankrupt = bankrupt;
    }

    public boolean isHasImmunity() {
        return hasImmunity;
    }

    public void setHasImmunity(boolean hasImmunity) {
        this.hasImmunity = hasImmunity;
    }

    public boolean hasImmunity() {
        return hasImmunity;
    }

    public void setImmunity(boolean hasImmunity) {
        this.hasImmunity = hasImmunity;
    }

    public boolean isHasSurrendered() {
        return hasSurrendered;
    }

    public void setHasSurrendered(boolean hasSurrendered) {
        this.hasSurrendered = hasSurrendered;
    }

    public boolean hasSurrendered() {
        return hasSurrendered;
    }

    public int getNetWorth() {
        int landValue = lands.stream().mapToInt(LandOwnership::getTotalValue).sum();
        return money + landValue;
    }

    public boolean canUseSkill() {
        return skillCd == 0 && !isBankrupt && !hasSurrendered;
    }

    public void decreaseSkillCd() {
        if (skillCd > 0) {
            skillCd--;
        }
    }

    public static class LandOwnership {
        private int cellIndex;
        private String cellName;
        private int basePrice;
        private int baseRent;
        private int houseLevel;
        private int houseCost;

        public LandOwnership() {
        }

        public LandOwnership(int cellIndex, String cellName, int basePrice, int baseRent, int houseLevel, int houseCost) {
            this.cellIndex = cellIndex;
            this.cellName = cellName;
            this.basePrice = basePrice;
            this.baseRent = baseRent;
            this.houseLevel = houseLevel;
            this.houseCost = houseCost;
        }

        // Getters and Setters
        public int getCellIndex() {
            return cellIndex;
        }

        public void setCellIndex(int cellIndex) {
            this.cellIndex = cellIndex;
        }

        public String getCellName() {
            return cellName;
        }

        public void setCellName(String cellName) {
            this.cellName = cellName;
        }

        public int getBasePrice() {
            return basePrice;
        }

        public void setBasePrice(int basePrice) {
            this.basePrice = basePrice;
        }

        public int getBaseRent() {
            return baseRent;
        }

        public void setBaseRent(int baseRent) {
            this.baseRent = baseRent;
        }

        public int getHouseLevel() {
            return houseLevel;
        }

        public void setHouseLevel(int houseLevel) {
            this.houseLevel = houseLevel;
        }

        public int getHouseCost() {
            return houseCost;
        }

        public void setHouseCost(int houseCost) {
            this.houseCost = houseCost;
        }

        public int getTotalValue() {
            return basePrice + (houseLevel * houseCost);
        }

        public int getCurrentRent() {
            return (int) (getTotalValue() * 0.1);
        }
    }
}
