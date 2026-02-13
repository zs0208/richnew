package com.richgame.model;

import java.util.*;

public class GameRoom {
    private String roomId;
    private List<GamePlayer> players;
    private GameMap map;
    private int currentPlayerIndex;
    private int currentTurn;
    private RoomStatus status;
    private long createTime;
    private long lastUpdateTime;
    private List<String> actionLogs;

    public enum RoomStatus {
        MATCHING,
        CHARACTER_SELECTION,
        PLAYING,
        ENDED
    }

    public GameRoom() {
        this.players = new ArrayList<>();
        this.currentPlayerIndex = 0;
        this.currentTurn = 1;
        this.status = RoomStatus.MATCHING;
        this.createTime = System.currentTimeMillis();
        this.lastUpdateTime = System.currentTimeMillis();
        this.actionLogs = new ArrayList<>();
    }

    public GameRoom(String roomId) {
        this.roomId = roomId;
        this.players = new ArrayList<>();
        this.currentPlayerIndex = 0;
        this.currentTurn = 1;
        this.status = RoomStatus.MATCHING;
        this.createTime = System.currentTimeMillis();
        this.lastUpdateTime = System.currentTimeMillis();
        this.actionLogs = new ArrayList<>();
    }

    // Getters and Setters
    public String getRoomId() {
        return roomId;
    }

    public void setRoomId(String roomId) {
        this.roomId = roomId;
    }

    public List<GamePlayer> getPlayers() {
        return players;
    }

    public void setPlayers(List<GamePlayer> players) {
        this.players = players;
    }

    public GameMap getMap() {
        return map;
    }

    public void setMap(GameMap map) {
        this.map = map;
    }

    public int getCurrentPlayerIndex() {
        return currentPlayerIndex;
    }

    public void setCurrentPlayerIndex(int currentPlayerIndex) {
        this.currentPlayerIndex = currentPlayerIndex;
    }

    public int getCurrentTurn() {
        return currentTurn;
    }

    public void setCurrentTurn(int currentTurn) {
        this.currentTurn = currentTurn;
    }

    public RoomStatus getStatus() {
        return status;
    }

    public void setStatus(RoomStatus status) {
        this.status = status;
    }

    public long getCreateTime() {
        return createTime;
    }

    public void setCreateTime(long createTime) {
        this.createTime = createTime;
    }

    public long getLastUpdateTime() {
        return lastUpdateTime;
    }

    public void setLastUpdateTime(long lastUpdateTime) {
        this.lastUpdateTime = lastUpdateTime;
    }

    public List<String> getActionLogs() {
        return actionLogs;
    }

    public void setActionLogs(List<String> actionLogs) {
        this.actionLogs = actionLogs;
    }

    // Methods
    public void addPlayer(GamePlayer player) {
        players.add(player);
        lastUpdateTime = System.currentTimeMillis();
    }

    public void removePlayer(String username) {
        players.removeIf(p -> p.getUsername().equals(username));
        lastUpdateTime = System.currentTimeMillis();
    }

    public GamePlayer getCurrentPlayer() {
        if (currentPlayerIndex >= players.size()) {
            currentPlayerIndex = 0;
        }
        return players.get(currentPlayerIndex);
    }

    public void nextPlayer() {
        currentPlayerIndex = (currentPlayerIndex + 1) % players.size();
        if (currentPlayerIndex == 0) {
            currentTurn++;
        }
        lastUpdateTime = System.currentTimeMillis();
    }

    public void addLog(String log) {
        actionLogs.add(log);
        if (actionLogs.size() > 100) {
            actionLogs.remove(0);
        }
    }
}
