package com.richgame.model;

public class Character {
    private int id;
    private String name;
    private int initialMoney;
    private Skill skill;
    private String avatar;
    private String purchaseType;
    private int price;

    public Character() {
    }

    public Character(int id, String name, int initialMoney, Skill skill, String avatar, String purchaseType, int price) {
        this.id = id;
        this.name = name;
        this.initialMoney = initialMoney;
        this.skill = skill;
        this.avatar = avatar;
        this.purchaseType = purchaseType;
        this.price = price;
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

    public int getInitialMoney() {
        return initialMoney;
    }

    public void setInitialMoney(int initialMoney) {
        this.initialMoney = initialMoney;
    }

    public Skill getSkill() {
        return skill;
    }

    public void setSkill(Skill skill) {
        this.skill = skill;
    }

    public String getAvatar() {
        return avatar;
    }

    public void setAvatar(String avatar) {
        this.avatar = avatar;
    }

    public String getPurchaseType() {
        return purchaseType;
    }

    public void setPurchaseType(String purchaseType) {
        this.purchaseType = purchaseType;
    }

    public int getPrice() {
        return price;
    }

    public void setPrice(int price) {
        this.price = price;
    }

    public static class Skill {
        private String name;
        private String description;
        private int cdTurns;

        public Skill() {
        }

        public Skill(String name, String description, int cdTurns) {
            this.name = name;
            this.description = description;
            this.cdTurns = cdTurns;
        }

        // Getters and Setters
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

        public int getCdTurns() {
            return cdTurns;
        }

        public void setCdTurns(int cdTurns) {
            this.cdTurns = cdTurns;
        }
    }
}
