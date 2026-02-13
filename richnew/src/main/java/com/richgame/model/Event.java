package com.richgame.model;

public class Event {
    private int id;
    private String description;
    private EventEffect effect;

    public Event() {
    }

    public Event(int id, String description, EventEffect effect) {
        this.id = id;
        this.description = description;
        this.effect = effect;
    }

    // Getters and Setters
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public EventEffect getEffect() {
        return effect;
    }

    public void setEffect(EventEffect effect) {
        this.effect = effect;
    }

    public static class EventEffect {
        private String type; // money, random_item, immunity, reset_skill_cd, lose_item, max_skill_cd
        private int value;

        public EventEffect() {
        }

        public EventEffect(String type, int value) {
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
