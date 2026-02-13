package com.richgame.service;

import com.richgame.model.*;
import com.richgame.model.GameRoom.RoomStatus;
import com.richgame.websocket.GameWebSocketHandler;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

@Service
public class GameService {

    @Autowired
    private ConfigService configService;

    @Autowired
    private UserService userService;

    @Autowired
    @Lazy
    private GameWebSocketHandler webSocketHandler;

    @Value("${game.max-players:2}")
    private int maxPlayers;

    @Value("${game.match-timeout:60000}")
    private long matchTimeout;

    @Value("${game.turn-timeout:30000}")
    private long turnTimeout;

    @Value("${game.max-turns:50}")
    private int maxTurns;

    @Value("${game.house-cost:1000}")
    private int houseCost;

    @Value("${game.rent-rate:0.1}")
    private double rentRate;

    @Value("${game.start-money:1000}")
    private int startMoney;

    private final Map<String, GameRoom> rooms = new ConcurrentHashMap<>();
    private final Map<String, String> userToRoom = new ConcurrentHashMap<>();
    private final Map<String, ScheduledFuture<?>> turnTimers = new ConcurrentHashMap<>();
    private final ScheduledExecutorService scheduler = Executors.newScheduledThreadPool(2);

    public GameService() {
        startRoomCleanupTask();
    }

    private void startRoomCleanupTask() {
        scheduler.scheduleAtFixedRate(() -> {
            long now = System.currentTimeMillis();
            rooms.entrySet().removeIf(entry -> {
                GameRoom room = entry.getValue();
                if (room.getStatus() == RoomStatus.MATCHING && now - room.getCreateTime() > matchTimeout) {
                    if (room.getPlayers().size() > 1) {
                        // 超时但有多人，开始游戏
                        startGame(room);
                        return false;
                    } else {
                        // 超时且只有一人或无人，解散房间
                        room.getPlayers().forEach(p -> userToRoom.remove(p.getUsername()));
                        return true;
                    }
                }
                return false;
            });
        }, 10, 10, TimeUnit.SECONDS);
    }

    public GameRoom findOrCreateRoom(String username) {
        // 清理用户到房间的旧映射(如果存在)
        userToRoom.remove(username);

        // 查找可加入的房间
        for (GameRoom room : rooms.values()) {
            if (room.getStatus() == RoomStatus.MATCHING && room.getPlayers().size() < maxPlayers) {
                if (!room.getPlayers().stream().anyMatch(p -> p.getUsername().equals(username))) {
                    addPlayerToRoom(room, username);
                    return room;
                }
            }
        }

        // 创建新房间
        String roomId = "room_" + System.currentTimeMillis();
        GameRoom newRoom = new GameRoom(roomId);
        rooms.put(roomId, newRoom);
        addPlayerToRoom(newRoom, username);
        return newRoom;
    }

    private void addPlayerToRoom(GameRoom room, String username) {
        GamePlayer player = new GamePlayer(username);
        room.addPlayer(player);
        userToRoom.put(username, room.getRoomId());

        if (room.getPlayers().size() >= maxPlayers) {
            startGame(room);
        }
    }

    private void startGame(GameRoom room) {
        room.setStatus(RoomStatus.CHARACTER_SELECTION);
        room.addLog("房间已满，开始角色选择阶段");

        // 30秒后随机选择未选择的玩家角色
        scheduler.schedule(() -> {
            if (room.getStatus() == RoomStatus.CHARACTER_SELECTION) {
                finalizeCharacterSelection(room);
            }
        }, 30, TimeUnit.SECONDS);
    }

    public boolean selectCharacter(String username, int characterId) {
        String roomId = userToRoom.get(username);
        if (roomId == null) {
            return false;
        }

        GameRoom room = rooms.get(roomId);
        if (room == null || room.getStatus() != RoomStatus.CHARACTER_SELECTION) {
            return false;
        }

        GamePlayer player = room.getPlayers().stream()
                .filter(p -> p.getUsername().equals(username))
                .findFirst()
                .orElse(null);

        if (player == null) {
            return false;
        }

        com.richgame.model.Character character = configService.getCharacter(characterId);
        if (character == null) {
            return false;
        }

        User user = userService.getUser(username);
        if (character.getPurchaseType().equals("paid") &&
                !user.getUnlockedCharacters().contains(characterId)) {
            return false;
        }

        player.setCharacter(character);
        player.setMoney(character.getInitialMoney());

        // 添加日志
        room.addLog(username + " 选择了角色: " + character.getName());

        // 检查是否所有玩家都选择了角色
        boolean allSelected = room.getPlayers().stream().allMatch(p -> p.getCharacter() != null);
        if (allSelected) {
            room.addLog("所有玩家都已选择角色，即将开始游戏...");
            finalizeCharacterSelection(room);
        } else {
            // 广播房间更新
            if (!room.getPlayers().isEmpty()) {
                broadcastRoomUpdate(room.getPlayers().get(0).getUsername());
            }
        }

        return true;
    }

    private void finalizeCharacterSelection(GameRoom room) {
        // 为未选择角色的玩家随机选择
        for (GamePlayer player : room.getPlayers()) {
            if (player.getCharacter() == null) {
                List<com.richgame.model.Character> freeCharacters = configService.getAllCharacters().stream()
                        .filter(c -> c.getPurchaseType().equals("free"))
                        .collect(Collectors.toList());
                if (!freeCharacters.isEmpty()) {
                    com.richgame.model.Character randomChar = freeCharacters.get(new Random().nextInt(freeCharacters.size()));
                    player.setCharacter(randomChar);
                    player.setMoney(randomChar.getInitialMoney());
                }
            }
        }

        // 随机选择地图
        List<GameMap> maps = configService.getAllMaps();
        GameMap selectedMap = maps.get(new Random().nextInt(maps.size()));
        room.setMap(selectedMap);

        // 应用商城消耗品效果
        applyConsumableEffects(room);

        room.setStatus(RoomStatus.PLAYING);
        room.addLog("游戏开始！地图: " + selectedMap.getName());

        // 广播房间更新，通知所有玩家游戏开始
        if (!room.getPlayers().isEmpty()) {
            broadcastRoomUpdate(room.getPlayers().get(0).getUsername());
        }

        startTurn(room);
    }

    private void applyConsumableEffects(GameRoom room) {
        for (GamePlayer player : room.getPlayers()) {
            User user = userService.getUser(player.getUsername());
            List<Integer> inventory = new ArrayList<>(user.getInventory());

            for (Integer itemId : inventory) {
                ShopProduct product = configService.getShopProduct(itemId);
                if (product != null && product.getType().equals("consumable")) {
                    if (product.getEffect().getType().equals("start_bonus_money")) {
                        player.setMoney(player.getMoney() + product.getEffect().getValue());
                        room.addLog(player.getUsername() + " 使用了 " + product.getName() + "，获得 " + product.getEffect().getValue() + " 元");
                        userService.removeItem(player.getUsername(), itemId);
                    } else if (product.getEffect().getType().equals("start_random_item")) {
                        List<Item> allItems = configService.getAllItems();
                        Item randomItem = allItems.get(new Random().nextInt(allItems.size()));
                        player.getItems().add(randomItem);
                        room.addLog(player.getUsername() + " 使用了 " + product.getName() + "，获得 " + randomItem.getName());
                        userService.removeItem(player.getUsername(), itemId);
                    }
                }
            }
        }
    }

    private void startTurn(GameRoom room) {
        GamePlayer currentPlayer = room.getCurrentPlayer();

        // 取消之前的定时器
        ScheduledFuture<?> oldTimer = turnTimers.get(room.getRoomId());
        if (oldTimer != null) {
            oldTimer.cancel(false);
        }

        // 减少技能CD
        for (GamePlayer player : room.getPlayers()) {
            player.decreaseSkillCd();
        }

        // 检查是否在监狱
        if (currentPlayer.isInJail()) {
            currentPlayer.setJailTurns(currentPlayer.getJailTurns() - 1);
            if (currentPlayer.getJailTurns() <= 0) {
                currentPlayer.setInJail(false);
                room.addLog(currentPlayer.getUsername() + " 走出监狱");
            } else {
                room.addLog(currentPlayer.getUsername() + " 还要在监狱待 " + currentPlayer.getJailTurns() + " 回合");
                nextTurn(room);
                return;
            }
        }

        room.addLog("轮到 " + currentPlayer.getUsername() + " 行动");

        // 30秒后自动掷骰子
        ScheduledFuture<?> newTimer = scheduler.schedule(() -> {
            if (room.getStatus() == RoomStatus.PLAYING && room.getPlayers().get(room.getCurrentPlayerIndex()) == currentPlayer) {
                if (currentPlayer.isOnline()) {
                    rollDiceAndEndTurn(room, currentPlayer);
                } else {
                    // 离线玩家自动掷骰子
                    rollDiceAndEndTurn(room, currentPlayer);
                }
            }
        }, turnTimeout, TimeUnit.MILLISECONDS);

        turnTimers.put(room.getRoomId(), newTimer);
    }

    public int rollDice(String username) {
        String roomId = userToRoom.get(username);
        if (roomId == null) {
            return 0;
        }

        GameRoom room = rooms.get(roomId);
        if (room == null || room.getStatus() != RoomStatus.PLAYING) {
            return 0;
        }

        GamePlayer currentPlayer = room.getCurrentPlayer();
        if (!currentPlayer.getUsername().equals(username)) {
            return 0;
        }

        // 取消当前回合的定时器
        ScheduledFuture<?> timer = turnTimers.get(room.getRoomId());
        if (timer != null) {
            timer.cancel(false);
            turnTimers.remove(room.getRoomId());
        }

        return rollDiceAndEndTurn(room, currentPlayer);
    }

    private int rollDiceAndEndTurn(GameRoom room, GamePlayer player) {
        if (player.isBankrupt() || player.hasSurrendered()) {
            nextTurn(room);
            return 0;
        }

        int diceValue = new Random().nextInt(6) + 1;
        room.addLog(player.getUsername() + " 掷出了 " + diceValue);

        // 移动玩家
        movePlayer(room, player, diceValue);

        // 广播房间更新
        if (!room.getPlayers().isEmpty()) {
            broadcastRoomUpdate(room.getPlayers().get(0).getUsername());
        }

        nextTurn(room);
        return diceValue;
    }

    private void movePlayer(GameRoom room, GamePlayer player, int steps) {
        for (int i = 0; i < steps; i++) {
            player.setPosition((player.getPosition() + 1) % room.getMap().getCells().size());

            // 经过起点
            if (player.getPosition() == 0) {
                player.setMoney(player.getMoney() + startMoney);
                room.addLog(player.getUsername() + " 经过起点，获得 " + startMoney + " 元");
            }
        }

        // 触发到达格子的效果
        triggerCellEffect(room, player);
    }

    private void triggerCellEffect(GameRoom room, GamePlayer player) {
        if (player.isBankrupt()) {
            return;
        }

        int position = player.getPosition();
        GameMap.Cell cell = room.getMap().getCells().get(position);

        switch (cell.getType()) {
            case "land":
                handleLandCell(room, player, cell);
                break;
            case "item":
                handleItemCell(room, player);
                break;
            case "random_event":
                handleRandomEventCell(room, player);
                break;
            case "jail":
                handleJailCell(room, player);
                break;
            case "start":
                room.addLog(player.getUsername() + " 到达起点");
                break;
        }
    }

    private void handleLandCell(GameRoom room, GamePlayer player, GameMap.Cell cell) {
        // 检查是否有玩家拥有这块地
        Optional<GamePlayer> owner = room.getPlayers().stream()
                .filter(p -> p.getLands().stream().anyMatch(l -> l.getCellIndex() == cell.getIndex()))
                .findFirst();

        if (!owner.isPresent()) {
            // 无主之地
            room.addLog(player.getUsername() + " 到达无主之地 " + cell.getName() + "，可以购买");
        } else if (owner.get() == player) {
            // 自己的地
            room.addLog(player.getUsername() + " 到达自己的土地 " + cell.getName() + "，可以盖房");
        } else {
            // 别人的地，支付租金
            GamePlayer landOwner = owner.get();
            GamePlayer.LandOwnership land = landOwner.getLands().stream()
                    .filter(l -> l.getCellIndex() == cell.getIndex())
                    .findFirst()
                    .orElse(null);

            if (land != null) {
                int rent = land.getCurrentRent();
                if (player.getMoney() >= rent) {
                    player.setMoney(player.getMoney() - rent);
                    landOwner.setMoney(landOwner.getMoney() + rent);
                    room.addLog(player.getUsername() + " 到达 " + landOwner.getUsername() + " 的土地 " + cell.getName() + "，支付租金 " + rent + " 元");
                } else {
                    // 破产处理
                    handleBankruptcy(room, player, rent);
                }
            }
        }
    }

    private void handleItemCell(GameRoom room, GamePlayer player) {
        List<Item> allItems = configService.getAllItems();
        Item randomItem = allItems.get(new Random().nextInt(allItems.size()));
        player.getItems().add(randomItem);
        room.addLog(player.getUsername() + " 获得道具: " + randomItem.getName());
    }

    private void handleRandomEventCell(GameRoom room, GamePlayer player) {
        List<Event> allEvents = configService.getAllEvents();
        Event randomEvent = allEvents.get(new Random().nextInt(allEvents.size()));
        room.addLog(player.getUsername() + " 触发随机事件: " + randomEvent.getDescription());

        applyEventEffect(room, player, randomEvent.getEffect());
    }

    private void applyEventEffect(GameRoom room, GamePlayer player, Event.EventEffect effect) {
        switch (effect.getType()) {
            case "money":
                player.setMoney(player.getMoney() + effect.getValue());
                if (effect.getValue() > 0) {
                    room.addLog(player.getUsername() + " 获得 " + effect.getValue() + " 元");
                } else {
                    room.addLog(player.getUsername() + " 损失 " + Math.abs(effect.getValue()) + " 元");
                    if (player.getMoney() < 0) {
                        handleBankruptcy(room, player, -player.getMoney());
                    }
                }
                break;
            case "random_item":
                List<Item> allItems = configService.getAllItems();
                Item randomItem = allItems.get(new Random().nextInt(allItems.size()));
                player.getItems().add(randomItem);
                room.addLog(player.getUsername() + " 获得道具: " + randomItem.getName());
                break;
            case "immunity":
                player.setHasImmunity(true);
                room.addLog(player.getUsername() + " 获得免疫保护");
                break;
            case "reset_skill_cd":
                player.setSkillCd(0);
                room.addLog(player.getUsername() + " 技能CD归零");
                break;
            case "lose_item":
                if (!player.getItems().isEmpty()) {
                    Item lostItem = player.getItems().remove(0);
                    room.addLog(player.getUsername() + " 失去道具: " + lostItem.getName());
                }
                break;
            case "max_skill_cd":
                if (player.getCharacter() != null) {
                    player.setSkillCd(player.getCharacter().getSkill().getCdTurns());
                    room.addLog(player.getUsername() + " 技能CD变为上限");
                }
                break;
        }
    }

    private void handleJailCell(GameRoom room, GamePlayer player) {
        player.setInJail(true);
        player.setJailTurns(1);
        room.addLog(player.getUsername() + " 被送入监狱");
    }

    private void handleBankruptcy(GameRoom room, GamePlayer player, int debt) {
        if (player.getMoney() + player.getNetWorth() >= debt) {
            // 可以变卖房产
            room.addLog(player.getUsername() + " 资金不足，需要变卖房产");
        } else {
            // 破产
            player.setIsBankrupt(true);
            room.addLog(player.getUsername() + " 破产出局");

            // 释放土地
            for (GamePlayer.LandOwnership land : player.getLands()) {
                room.getPlayers().forEach(p -> {
                    if (p != player) {
                        p.getLands().removeIf(l -> l.getCellIndex() == land.getCellIndex());
                    }
                });
            }
            player.getLands().clear();

            checkGameEnd(room);
        }
    }

    public boolean buyLand(String username, int cellIndex) {
        String roomId = userToRoom.get(username);
        if (roomId == null) {
            return false;
        }

        GameRoom room = rooms.get(roomId);
        if (room == null || room.getStatus() != RoomStatus.PLAYING) {
            return false;
        }

        GamePlayer currentPlayer = room.getCurrentPlayer();
        if (!currentPlayer.getUsername().equals(username)) {
            return false;
        }

        GameMap.Cell cell = room.getMap().getCells().stream()
                .filter(c -> c.getIndex() == cellIndex)
                .findFirst()
                .orElse(null);

        if (cell == null || !cell.getType().equals("land")) {
            return false;
        }

        // 检查是否已有主人
        if (room.getPlayers().stream().anyMatch(p ->
                p.getLands().stream().anyMatch(l -> l.getCellIndex() == cellIndex))) {
            return false;
        }

        if (currentPlayer.getMoney() < cell.getPrice()) {
            return false;
        }

        currentPlayer.setMoney(currentPlayer.getMoney() - cell.getPrice());
        GamePlayer.LandOwnership land = new GamePlayer.LandOwnership(
                cellIndex, cell.getName(), cell.getPrice(), cell.getBaseRent(), 0, houseCost
        );
        currentPlayer.getLands().add(land);
        room.addLog(currentPlayer.getUsername() + " 购买了土地 " + cell.getName() + "，花费 " + cell.getPrice() + " 元");

        // 广播房间更新
        if (!room.getPlayers().isEmpty()) {
            broadcastRoomUpdate(room.getPlayers().get(0).getUsername());
        }

        return true;
    }

    public boolean buildHouse(String username, int cellIndex) {
        String roomId = userToRoom.get(username);
        if (roomId == null) {
            return false;
        }

        GameRoom room = rooms.get(roomId);
        if (room == null || room.getStatus() != RoomStatus.PLAYING) {
            return false;
        }

        GamePlayer currentPlayer = room.getCurrentPlayer();
        if (!currentPlayer.getUsername().equals(username)) {
            return false;
        }

        GamePlayer.LandOwnership land = currentPlayer.getLands().stream()
                .filter(l -> l.getCellIndex() == cellIndex)
                .findFirst()
                .orElse(null);

        if (land == null) {
            return false;
        }

        if (currentPlayer.getMoney() < houseCost) {
            return false;
        }

        currentPlayer.setMoney(currentPlayer.getMoney() - houseCost);
        land.setHouseLevel(land.getHouseLevel() + 1);
        room.addLog(currentPlayer.getUsername() + " 在 " + land.getCellName() + " 盖了一栋房子");

        // 广播房间更新
        if (!room.getPlayers().isEmpty()) {
            broadcastRoomUpdate(room.getPlayers().get(0).getUsername());
        }

        return true;
    }

    public boolean useSkill(String username, String targetUsername) {
        String roomId = userToRoom.get(username);
        if (roomId == null) {
            return false;
        }

        GameRoom room = rooms.get(roomId);
        if (room == null || room.getStatus() != RoomStatus.PLAYING) {
            return false;
        }

        GamePlayer player = room.getPlayers().stream()
                .filter(p -> p.getUsername().equals(username))
                .findFirst()
                .orElse(null);

        if (player == null || !player.canUseSkill()) {
            return false;
        }

        com.richgame.model.Character character = player.getCharacter();
        if (character == null) {
            return false;
        }

        GamePlayer targetPlayer = null;
        if (targetUsername != null) {
            targetPlayer = room.getPlayers().stream()
                    .filter(p -> p.getUsername().equals(targetUsername))
                    .findFirst()
                    .orElse(null);
            if (targetPlayer == null) {
                return false;
            }

            // 检查目标是否有免疫
            if (targetPlayer.hasImmunity()) {
                targetPlayer.setHasImmunity(false);
                player.setSkillCd(character.getSkill().getCdTurns());
                room.addLog(targetPlayer.getUsername() + " 使用免疫保护，抵挡了 " + player.getUsername() + " 的技能");
                // 广播房间更新
                if (!room.getPlayers().isEmpty()) {
                    broadcastRoomUpdate(room.getPlayers().get(0).getUsername());
                }
                return true;
            }
        }

        // 执行技能效果
        boolean success = executeSkill(room, player, targetPlayer, character);

        if (success) {
            player.setSkillCd(character.getSkill().getCdTurns());
            // 广播房间更新
            if (!room.getPlayers().isEmpty()) {
                broadcastRoomUpdate(room.getPlayers().get(0).getUsername());
            }
        }

        return success;
    }

    private boolean executeSkill(GameRoom room, GamePlayer player, GamePlayer target, com.richgame.model.Character character) {
        String skillName = character.getSkill().getName();

        switch (skillName) {
            case "房产原价售":
                // 阿强的技能：原价出售房产
                int totalLandValue = player.getLands().stream().mapToInt(GamePlayer.LandOwnership::getTotalValue).sum();
                if (totalLandValue > 0) {
                    player.setMoney(player.getMoney() + totalLandValue);
                    room.addLog(player.getUsername() + " 使用技能，原价出售所有房产，获得 " + totalLandValue + " 元");
                    player.getLands().clear();
                    return true;
                }
                return false;

            case "半价购地":
                // 阿帅的技能：半价购买别人土地
                if (target != null && player.getPosition() == target.getPosition()) {
                    GamePlayer.LandOwnership land = target.getLands().stream()
                            .filter(l -> l.getCellIndex() == player.getPosition())
                            .findFirst()
                            .orElse(null);

                    if (land != null) {
                        int cost = land.getTotalValue() / 2;
                        if (player.getMoney() >= cost) {
                            player.setMoney(player.getMoney() - cost);
                            target.setMoney(target.getMoney() + cost);
                            target.getLands().remove(land);
                            player.getLands().add(land);
                            room.addLog(player.getUsername() + " 使用技能，半价购买了 " + target.getUsername() + " 的土地");
                            return true;
                        }
                    }
                }
                return false;

            case "金钱掠夺":
                // 阿兰的技能：获取指定玩家的30%金钱
                if (target != null) {
                    int stolen = target.getMoney() / 3;
                    target.setMoney(target.getMoney() - stolen);
                    player.setMoney(player.getMoney() + stolen);
                    room.addLog(player.getUsername() + " 使用技能，从 " + target.getUsername() + " 那里抢夺了 " + stolen + " 元");
                    return true;
                }
                return false;

            case "技能互换":
                // 左慈的技能：与别人互换技能
                if (target != null && target.getCharacter() != null) {
                    com.richgame.model.Character tempChar = player.getCharacter();
                    player.setCharacter(target.getCharacter());
                    target.setCharacter(tempChar);
                    room.addLog(player.getUsername() + " 与 " + target.getUsername() + " 互换技能");
                    return true;
                }
                return false;

            case "房产互换":
                // 刘禅的技能：与别人互换房产
                if (target != null) {
                    List<GamePlayer.LandOwnership> tempLands = new ArrayList<>(player.getLands());
                    player.getLands().clear();
                    player.getLands().addAll(target.getLands());
                    target.getLands().clear();
                    target.getLands().addAll(tempLands);
                    room.addLog(player.getUsername() + " 与 " + target.getUsername() + " 互换房产");
                    return true;
                }
                return false;

            case "道具互换":
                // 刘备的技能：与别人互换道具
                if (target != null) {
                    List<Item> tempItems = new ArrayList<>(player.getItems());
                    player.getItems().clear();
                    player.getItems().addAll(target.getItems());
                    target.getItems().clear();
                    target.getItems().addAll(tempItems);
                    room.addLog(player.getUsername() + " 与 " + target.getUsername() + " 互换道具");
                    return true;
                }
                return false;

            case "金钱互换":
                // 张辽的技能：与别人互换金钱
                if (target != null) {
                    int tempMoney = player.getMoney();
                    player.setMoney(target.getMoney());
                    target.setMoney(tempMoney);
                    room.addLog(player.getUsername() + " 与 " + target.getUsername() + " 互换金钱");
                    return true;
                }
                return false;

            case "毁地":
                // 吕布的技能：摧毁指定玩家一块土地
                if (target != null && !target.getLands().isEmpty()) {
                    GamePlayer.LandOwnership land = target.getLands().get(0);
                    target.getLands().remove(0);
                    room.addLog(player.getUsername() + " 使用技能，摧毁了 " + target.getUsername() + " 的土地 " + land.getCellName());
                    return true;
                }
                return false;

            default:
                return false;
        }
    }

    public boolean useItem(String username, int itemId, String targetUsername, int diceValue) {
        String roomId = userToRoom.get(username);
        if (roomId == null) {
            return false;
        }

        GameRoom room = rooms.get(roomId);
        if (room == null || room.getStatus() != RoomStatus.PLAYING) {
            return false;
        }

        GamePlayer player = room.getPlayers().stream()
                .filter(p -> p.getUsername().equals(username))
                .findFirst()
                .orElse(null);

        if (player == null || player.isBankrupt() || player.hasSurrendered()) {
            return false;
        }

        Item item = player.getItems().stream()
                .filter(i -> i.getId() == itemId)
                .findFirst()
                .orElse(null);

        if (item == null) {
            return false;
        }

        GamePlayer targetPlayer = null;
        if (targetUsername != null) {
            targetPlayer = room.getPlayers().stream()
                    .filter(p -> p.getUsername().equals(targetUsername))
                    .findFirst()
                    .orElse(null);
            if (targetPlayer == null) {
                return false;
            }

            // 检查目标是否有免疫
            if (targetPlayer.hasImmunity()) {
                targetPlayer.setHasImmunity(false);
                player.getItems().remove(item);
                room.addLog(targetPlayer.getUsername() + " 使用免疫保护，抵挡了 " + player.getUsername() + " 的道具");
                // 广播房间更新
                if (!room.getPlayers().isEmpty()) {
                    broadcastRoomUpdate(room.getPlayers().get(0).getUsername());
                }
                return true;
            }
        }

        // 执行道具效果
        boolean success = executeItemEffect(room, player, targetPlayer, item, diceValue);

        if (success) {
            player.getItems().remove(item);
            // 广播房间更新
            if (!room.getPlayers().isEmpty()) {
                broadcastRoomUpdate(room.getPlayers().get(0).getUsername());
            }
        }

        return success;
    }

    private boolean executeItemEffect(GameRoom room, GamePlayer player, GamePlayer target, Item item, int diceValue) {
        switch (item.getType()) {
            case "rob_item":
                // 抢夺卡：抢夺别人道具
                if (target != null && !target.getItems().isEmpty()) {
                    Item stolenItem = target.getItems().remove(0);
                    player.getItems().add(stolenItem);
                    room.addLog(player.getUsername() + " 使用抢夺卡，从 " + target.getUsername() + " 那里抢夺了 " + stolenItem.getName());
                    return true;
                }
                return false;

            case "equalize_money":
                // 均富卡：平均两人金钱
                if (target != null) {
                    int total = player.getMoney() + target.getMoney();
                    int avg = total / 2;
                    player.setMoney(avg);
                    target.setMoney(avg);
                    room.addLog(player.getUsername() + " 使用均富卡，与 " + target.getUsername() + " 平均金钱");
                    return true;
                }
                return false;

            case "destroy_land":
                // 破坏卡：让别人一块土地变为无主之地
                if (target != null && !target.getLands().isEmpty()) {
                    GamePlayer.LandOwnership land = target.getLands().get(0);
                    target.getLands().remove(0);
                    room.addLog(player.getUsername() + " 使用破坏卡，使 " + target.getUsername() + " 的土地 " + land.getCellName() + " 变为无主之地");
                    return true;
                }
                return false;

            case "swap_items":
                // 道具交换卡：与1人交换道具
                if (target != null) {
                    List<Item> tempItems = new ArrayList<>(player.getItems());
                    player.getItems().clear();
                    player.getItems().addAll(target.getItems());
                    target.getItems().clear();
                    target.getItems().addAll(tempItems);
                    room.addLog(player.getUsername() + " 使用道具交换卡，与 " + target.getUsername() + " 交换道具");
                    return true;
                }
                return false;

            case "control_dice":
                // 遥控卡：指定骰子数
                if (diceValue >= 1 && diceValue <= 6) {
                    room.addLog(player.getUsername() + " 使用遥控卡，指定骰子数为 " + diceValue);
                    // 这个效果会在掷骰子时应用
                    return true;
                }
                return false;

            case "swap_skill":
                // 技能交换卡：与1人交换角色技能，双方技能CD归0
                if (target != null && target.getCharacter() != null) {
                    com.richgame.model.Character tempChar = player.getCharacter();
                    player.setCharacter(target.getCharacter());
                    target.setCharacter(tempChar);
                    player.setSkillCd(0);
                    target.setSkillCd(0);
                    room.addLog(player.getUsername() + " 使用技能交换卡，与 " + target.getUsername() + " 交换技能");
                    return true;
                }
                return false;

            default:
                return false;
        }
    }

    public boolean sellLand(String username, int cellIndex) {
        String roomId = userToRoom.get(username);
        if (roomId == null) {
            return false;
        }

        GameRoom room = rooms.get(roomId);
        if (room == null || room.getStatus() != RoomStatus.PLAYING) {
            return false;
        }

        GamePlayer player = room.getPlayers().stream()
                .filter(p -> p.getUsername().equals(username))
                .findFirst()
                .orElse(null);

        if (player == null) {
            return false;
        }

        GamePlayer.LandOwnership land = player.getLands().stream()
                .filter(l -> l.getCellIndex() == cellIndex)
                .findFirst()
                .orElse(null);

        if (land == null) {
            return false;
        }

        int sellPrice = land.getTotalValue() / 2;
        player.setMoney(player.getMoney() + sellPrice);
        player.getLands().remove(land);
        room.addLog(player.getUsername() + " 变卖土地 " + land.getCellName() + "，获得 " + sellPrice + " 元");

        // 广播房间更新
        if (!room.getPlayers().isEmpty()) {
            broadcastRoomUpdate(room.getPlayers().get(0).getUsername());
        }

        return true;
    }

    public boolean surrender(String username) {
        String roomId = userToRoom.get(username);
        if (roomId == null) {
            return false;
        }

        GameRoom room = rooms.get(roomId);
        if (room == null || room.getStatus() != RoomStatus.PLAYING) {
            return false;
        }

        GamePlayer player = room.getPlayers().stream()
                .filter(p -> p.getUsername().equals(username))
                .findFirst()
                .orElse(null);

        if (player == null || player.hasSurrendered()) {
            return false;
        }

        player.setHasSurrendered(true);
        room.addLog(player.getUsername() + " 投降出局");

        // 广播房间更新
        if (!room.getPlayers().isEmpty()) {
            broadcastRoomUpdate(room.getPlayers().get(0).getUsername());
        }

        checkGameEnd(room);
        return true;
    }

    private void nextTurn(GameRoom room) {
        if (room.getStatus() != RoomStatus.PLAYING) {
            return;
        }

        room.nextPlayer();

        // 检查是否达到最大回合数
        if (room.getCurrentTurn() > maxTurns) {
            endGame(room);
            return;
        }

        // 检查是否只剩一名玩家
        long activePlayers = room.getPlayers().stream()
                .filter(p -> !p.isBankrupt() && !p.hasSurrendered())
                .count();

        if (activePlayers <= 1) {
            endGame(room);
            return;
        }

        startTurn(room);

        // 广播房间更新,通知下一个玩家
        if (!room.getPlayers().isEmpty()) {
            broadcastRoomUpdate(room.getPlayers().get(0).getUsername());
        }
    }

    private void checkGameEnd(GameRoom room) {
        long activePlayers = room.getPlayers().stream()
                .filter(p -> !p.isBankrupt() && !p.hasSurrendered())
                .count();

        if (activePlayers <= 1) {
            endGame(room);
        }
    }

    private void endGame(GameRoom room) {
        room.setStatus(RoomStatus.ENDED);

        // 取消该房间的定时器
        ScheduledFuture<?> timer = turnTimers.remove(room.getRoomId());
        if (timer != null) {
            timer.cancel(false);
        }

        // 计算排名
        List<GamePlayer> activePlayers = room.getPlayers().stream()
                .filter(p -> !p.isBankrupt() && !p.hasSurrendered())
                .sorted((a, b) -> Integer.compare(b.getNetWorth(), a.getNetWorth()))
                .collect(Collectors.toList());

        room.addLog("游戏结束！最终排名：");
        for (int i = 0; i < activePlayers.size(); i++) {
            GamePlayer player = activePlayers.get(i);
            room.addLog((i + 1) + ". " + player.getUsername() + " - 身价: " + player.getNetWorth());

            // 发放奖励
            int diamonds = 0;
            int points = 0;
            if (i == 0) {
                diamonds = 5;
                points = 5;
            } else if (i == 1) {
                diamonds = 2;
                points = 2;
            } else if (i == 2) {
                diamonds = 1;
                points = 1;
            }

            if (diamonds > 0) {
                userService.addDiamonds(player.getUsername(), diamonds);
            }
            if (points > 0) {
                userService.addPoints(player.getUsername(), points);
            }
        }

        // 广播房间更新
        if (!room.getPlayers().isEmpty()) {
            broadcastRoomUpdate(room.getPlayers().get(0).getUsername());
        }

        // 立即清理用户到房间的映射,避免玩家再次匹配时获取到旧房间
        room.getPlayers().forEach(p -> userToRoom.remove(p.getUsername()));

        // 延迟删除房间
        scheduler.schedule(() -> {
            rooms.remove(room.getRoomId());
        }, 1, TimeUnit.MINUTES);
    }

    public GameRoom getPlayerRoom(String username) {
        String roomId = userToRoom.get(username);
        return roomId != null ? rooms.get(roomId) : null;
    }

    public void updatePlayerOnlineStatus(String username, boolean isOnline) {
        String roomId = userToRoom.get(username);
        if (roomId != null) {
            GameRoom room = rooms.get(roomId);
            if (room != null) {
                room.getPlayers().stream()
                        .filter(p -> p.getUsername().equals(username))
                        .forEach(p -> p.setOnline(isOnline));
            }
        }
    }

    public boolean leaveRoom(String username) {
        String roomId = userToRoom.get(username);
        if (roomId == null) {
            return false;
        }

        GameRoom room = rooms.get(roomId);
        if (room == null) {
            return false;
        }

        if (room.getStatus() == RoomStatus.MATCHING) {
            room.removePlayer(username);
            userToRoom.remove(username);

            if (room.getPlayers().isEmpty()) {
                rooms.remove(roomId);
            }
            return true;
        }

        return false;
    }

    public void broadcastRoomUpdate(String username) {
        String roomId = userToRoom.get(username);
        if (roomId != null) {
            GameRoom room = rooms.get(roomId);
            if (room != null) {
                webSocketHandler.broadcastRoomUpdate(username);
            }
        }
    }
}
