package com.richgame.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.richgame.model.*;
import org.springframework.stereotype.Service;
import org.springframework.beans.factory.annotation.Value;

import javax.annotation.PostConstruct;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class ConfigService {

    @Value("${file.storage.path:./data}")
    private String storagePath;

    private final ObjectMapper objectMapper = new ObjectMapper();

    private Map<Integer, com.richgame.model.Character> characters = new HashMap<>();
    private Map<Integer, GameMap> maps = new HashMap<>();
    private Map<Integer, Item> items = new HashMap<>();
    private Map<Integer, Event> events = new HashMap<>();
    private Map<Integer, ShopProduct> shopProducts = new HashMap<>();

    @PostConstruct
    public void loadConfigs() {
        try {
            loadCharacters();
            loadMaps();
            loadItems();
            loadEvents();
            loadShopProducts();
            System.out.println("所有配置加载成功");
        } catch (IOException e) {
            System.err.println("加载配置失败: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void ensureStoragePathExists() {
        File dir = new File(storagePath);
        if (!dir.exists()) {
            dir.mkdirs();
        }
    }

    private void loadCharacters() throws IOException {
        String configPath = "src/main/resources/config/characters.json";
        CharacterConfig config = objectMapper.readValue(new File(configPath), CharacterConfig.class);
        for (com.richgame.model.Character character : config.characters) {
            characters.put(character.getId(), character);
        }
        System.out.println("加载了 " + characters.size() + " 个角色配置");
    }

    private void loadMaps() throws IOException {
        String configPath = "src/main/resources/config/maps.json";
        MapConfig config = objectMapper.readValue(new File(configPath), MapConfig.class);
        for (GameMap map : config.maps) {
            maps.put(map.getId(), map);
        }
        System.out.println("加载了 " + maps.size() + " 张地图配置");
    }

    private void loadItems() throws IOException {
        String configPath = "src/main/resources/config/items.json";
        ItemConfig config = objectMapper.readValue(new File(configPath), ItemConfig.class);
        for (Item item : config.items) {
            items.put(item.getId(), item);
        }
        System.out.println("加载了 " + items.size() + " 个道具配置");
    }

    private void loadEvents() throws IOException {
        String configPath = "src/main/resources/config/events.json";
        EventConfig config = objectMapper.readValue(new File(configPath), EventConfig.class);
        for (Event event : config.events) {
            events.put(event.getId(), event);
        }
        System.out.println("加载了 " + events.size() + " 个随机事件配置");
    }

    private void loadShopProducts() throws IOException {
        String configPath = "src/main/resources/config/shop.json";
        ShopConfig config = objectMapper.readValue(new File(configPath), ShopConfig.class);
        for (ShopProduct product : config.products) {
            shopProducts.put(product.getId(), product);
        }
        System.out.println("加载了 " + shopProducts.size() + " 个商城商品配置");
    }

    public List<com.richgame.model.Character> getAllCharacters() {
        return new ArrayList<>(characters.values());
    }

    public com.richgame.model.Character getCharacter(int id) {
        return characters.get(id);
    }

    public List<GameMap> getAllMaps() {
        return new ArrayList<>(maps.values());
    }

    public GameMap getMap(int id) {
        return maps.get(id);
    }

    public List<Item> getAllItems() {
        return new ArrayList<>(items.values());
    }

    public Item getItem(int id) {
        return items.get(id);
    }

    public List<Event> getAllEvents() {
        return new ArrayList<>(events.values());
    }

    public Event getEvent(int id) {
        return events.get(id);
    }

    public List<ShopProduct> getAllShopProducts() {
        return new ArrayList<>(shopProducts.values());
    }

    public ShopProduct getShopProduct(int id) {
        return shopProducts.get(id);
    }

    // 配置类
    private static class CharacterConfig {
        public List<com.richgame.model.Character> characters;
    }

    private static class MapConfig {
        public List<GameMap> maps;
    }

    private static class ItemConfig {
        public List<Item> items;
    }

    private static class EventConfig {
        public List<Event> events;
    }

    private static class ShopConfig {
        public List<ShopProduct> products;
    }
}
