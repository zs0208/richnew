package com.richgame.controller;

import com.richgame.model.Character;
import com.richgame.model.Item;
import com.richgame.model.ShopProduct;
import com.richgame.service.ConfigService;
import com.richgame.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/shop")
@CrossOrigin(origins = "*")
public class ShopController {

    @Autowired
    private ConfigService configService;

    @Autowired
    private UserService userService;

    @GetMapping("/products")
    public ResponseEntity<?> getShopProducts() {
        List<ShopProduct> products = configService.getAllShopProducts();
        return ResponseEntity.ok(products);
    }

    @GetMapping("/characters")
    public ResponseEntity<?> getCharacters() {
        List<Character> characters = configService.getAllCharacters();
        return ResponseEntity.ok(characters);
    }

    @GetMapping("/items")
    public ResponseEntity<?> getItems() {
        List<Item> items = configService.getAllItems();
        return ResponseEntity.ok(items);
    }

    @PostMapping("/buy-character")
    public ResponseEntity<?> buyCharacter(@RequestBody Map<String, Object> request) {
        String username = (String) request.get("username");
        Integer characterId = (Integer) request.get("characterId");

        if (username == null || username.isEmpty() || characterId == null) {
            return ResponseEntity.badRequest().body(Map.of("success", false, "message", "参数不完整"));
        }

        Character character = configService.getCharacter(characterId);
        if (character == null) {
            return ResponseEntity.badRequest().body(Map.of("success", false, "message", "角色不存在"));
        }

        if (!character.getPurchaseType().equals("paid")) {
            return ResponseEntity.badRequest().body(Map.of("success", false, "message", "该角色是免费角色"));
        }

        com.richgame.model.User user = userService.getUser(username);
        if (user.getUnlockedCharacters().contains(characterId)) {
            return ResponseEntity.badRequest().body(Map.of("success", false, "message", "已拥有该角色"));
        }

        if (user.getDiamonds() < character.getPrice()) {
            return ResponseEntity.badRequest().body(Map.of("success", false, "message", "钻石不足"));
        }

        boolean success = userService.deductDiamonds(username, character.getPrice()) &&
                          userService.unlockCharacter(username, characterId);

        if (success) {
            return ResponseEntity.ok(Map.of("success", true, "message", "购买成功"));
        } else {
            return ResponseEntity.badRequest().body(Map.of("success", false, "message", "购买失败"));
        }
    }

    @PostMapping("/buy-product")
    public ResponseEntity<?> buyProduct(@RequestBody Map<String, Object> request) {
        String username = (String) request.get("username");
        Integer productId = (Integer) request.get("productId");

        if (username == null || username.isEmpty() || productId == null) {
            return ResponseEntity.badRequest().body(Map.of("success", false, "message", "参数不完整"));
        }

        ShopProduct product = configService.getShopProduct(productId);
        if (product == null) {
            return ResponseEntity.badRequest().body(Map.of("success", false, "message", "商品不存在"));
        }

        com.richgame.model.User user = userService.getUser(username);
        if (user.getDiamonds() < product.getPrice()) {
            return ResponseEntity.badRequest().body(Map.of("success", false, "message", "钻石不足"));
        }

        boolean success = userService.deductDiamonds(username, product.getPrice()) &&
                          userService.purchaseItem(username, productId);

        if (success) {
            return ResponseEntity.ok(Map.of("success", true, "message", "购买成功"));
        } else {
            return ResponseEntity.badRequest().body(Map.of("success", false, "message", "购买失败"));
        }
    }
}
