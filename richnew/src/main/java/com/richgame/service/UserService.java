package com.richgame.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.richgame.model.User;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.annotation.PostConstruct;
import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class UserService {

    @Value("${file.storage.path:./data}")
    private String storagePath;

    private final ObjectMapper objectMapper = new ObjectMapper();
    private final Map<String, User> userCache = new ConcurrentHashMap<>();

    @PostConstruct
    public void init() {
        ensureStoragePathExists();
        loadUsers();
    }

    private void ensureStoragePathExists() {
        File dir = new File(storagePath);
        if (!dir.exists()) {
            dir.mkdirs();
        }
    }

    private void loadUsers() {
        try {
            File usersFile = new File(storagePath, "users.json");
            if (usersFile.exists()) {
                UserStorage storage = objectMapper.readValue(usersFile, UserStorage.class);
                userCache.putAll(storage.users);
                System.out.println("加载了 " + userCache.size() + " 个用户");
            }
        } catch (IOException e) {
            System.err.println("加载用户数据失败: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void saveUsers() {
        try {
            File usersFile = new File(storagePath, "users.json");
            UserStorage storage = new UserStorage();
            storage.users = new HashMap<>(userCache);
            objectMapper.writeValue(usersFile, storage);
        } catch (IOException e) {
            System.err.println("保存用户数据失败: " + e.getMessage());
            e.printStackTrace();
        }
    }

    public boolean register(String username, String password) {
        if (userCache.containsKey(username)) {
            return false;
        }
        User user = new User(username, password);
        userCache.put(username, user);
        saveUsers();
        System.out.println("用户注册成功: " + username);
        return true;
    }

    public User login(String username, String password) {
        User user = userCache.get(username);
        if (user != null && user.getPassword().equals(password)) {
            return user;
        }
        return null;
    }

    public User getUser(String username) {
        return userCache.get(username);
    }

    public void updateUser(User user) {
        userCache.put(user.getUsername(), user);
        saveUsers();
    }

    public boolean unlockCharacter(String username, int characterId) {
        User user = userCache.get(username);
        if (user == null) {
            return false;
        }
        if (user.getUnlockedCharacters().contains(characterId)) {
            return false;
        }
        user.getUnlockedCharacters().add(characterId);
        saveUsers();
        return true;
    }

    public boolean purchaseItem(String username, int itemId) {
        User user = userCache.get(username);
        if (user == null) {
            return false;
        }
        user.getInventory().add(itemId);
        saveUsers();
        return true;
    }

    public boolean addDiamonds(String username, int amount) {
        User user = userCache.get(username);
        if (user == null) {
            return false;
        }
        user.setDiamonds(user.getDiamonds() + amount);
        saveUsers();
        return true;
    }

    public boolean deductDiamonds(String username, int amount) {
        User user = userCache.get(username);
        if (user == null || user.getDiamonds() < amount) {
            return false;
        }
        user.setDiamonds(user.getDiamonds() - amount);
        saveUsers();
        return true;
    }

    public boolean addPoints(String username, int amount) {
        User user = userCache.get(username);
        if (user == null) {
            return false;
        }
        user.setPoints(user.getPoints() + amount);
        saveUsers();
        return true;
    }

    public boolean removeItem(String username, int itemId) {
        User user = userCache.get(username);
        if (user == null) {
            return false;
        }
        boolean removed = user.getInventory().remove(Integer.valueOf(itemId));
        if (removed) {
            saveUsers();
        }
        return removed;
    }

    private static class UserStorage {
        public Map<String, User> users;
    }
}
