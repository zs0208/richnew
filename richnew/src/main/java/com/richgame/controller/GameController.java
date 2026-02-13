package com.richgame.controller;

import com.richgame.model.*;
import com.richgame.service.GameService;
import com.richgame.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/game")
@CrossOrigin(origins = "*")
public class GameController {

    @Autowired
    private GameService gameService;

    @Autowired
    private UserService userService;

    @PostMapping("/match")
    public ResponseEntity<?> match(@RequestBody Map<String, String> request) {
        String username = request.get("username");

        if (username == null || username.isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of("success", false, "message", "用户名不能为空"));
        }

        GameRoom room = gameService.findOrCreateRoom(username);
        gameService.updatePlayerOnlineStatus(username, true);

        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("roomId", room.getRoomId());
        response.put("playerCount", room.getPlayers().size());
        response.put("status", room.getStatus().toString());
        response.put("players", room.getPlayers().stream().map(p -> {
            Map<String, Object> playerInfo = new HashMap<>();
            playerInfo.put("username", p.getUsername());
            playerInfo.put("isOnline", p.isOnline());
            return playerInfo;
        }).toList());

        return ResponseEntity.ok(response);
    }

    @PostMapping("/cancel-match")
    public ResponseEntity<?> cancelMatch(@RequestBody Map<String, String> request) {
        String username = request.get("username");

        if (username == null || username.isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of("success", false, "message", "用户名不能为空"));
        }

        boolean success = gameService.leaveRoom(username);
        if (success) {
            return ResponseEntity.ok(Map.of("success", true, "message", "已取消匹配"));
        } else {
            return ResponseEntity.badRequest().body(Map.of("success", false, "message", "无法取消匹配"));
        }
    }

    @PostMapping("/select-character")
    public ResponseEntity<?> selectCharacter(@RequestBody Map<String, Object> request) {
        String username = (String) request.get("username");
        Integer characterId = (Integer) request.get("characterId");

        if (username == null || username.isEmpty() || characterId == null) {
            return ResponseEntity.badRequest().body(Map.of("success", false, "message", "参数不完整"));
        }

        boolean success = gameService.selectCharacter(username, characterId);
        if (success) {
            return ResponseEntity.ok(Map.of("success", true, "message", "角色选择成功"));
        } else {
            return ResponseEntity.badRequest().body(Map.of("success", false, "message", "角色选择失败"));
        }
    }

    @PostMapping("/roll-dice")
    public ResponseEntity<?> rollDice(@RequestBody Map<String, String> request) {
        String username = request.get("username");

        if (username == null || username.isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of("success", false, "message", "用户名不能为空"));
        }

        int diceValue = gameService.rollDice(username);
        if (diceValue > 0) {
            return ResponseEntity.ok(Map.of("success", true, "diceValue", diceValue));
        } else {
            return ResponseEntity.badRequest().body(Map.of("success", false, "message", "掷骰子失败"));
        }
    }

    @PostMapping("/buy-land")
    public ResponseEntity<?> buyLand(@RequestBody Map<String, Object> request) {
        String username = (String) request.get("username");
        Integer cellIndex = (Integer) request.get("cellIndex");

        if (username == null || username.isEmpty() || cellIndex == null) {
            return ResponseEntity.badRequest().body(Map.of("success", false, "message", "参数不完整"));
        }

        boolean success = gameService.buyLand(username, cellIndex);
        if (success) {
            return ResponseEntity.ok(Map.of("success", true, "message", "购买土地成功"));
        } else {
            return ResponseEntity.badRequest().body(Map.of("success", false, "message", "购买土地失败"));
        }
    }

    @PostMapping("/build-house")
    public ResponseEntity<?> buildHouse(@RequestBody Map<String, Object> request) {
        String username = (String) request.get("username");
        Integer cellIndex = (Integer) request.get("cellIndex");

        if (username == null || username.isEmpty() || cellIndex == null) {
            return ResponseEntity.badRequest().body(Map.of("success", false, "message", "参数不完整"));
        }

        boolean success = gameService.buildHouse(username, cellIndex);
        if (success) {
            return ResponseEntity.ok(Map.of("success", true, "message", "盖房成功"));
        } else {
            return ResponseEntity.badRequest().body(Map.of("success", false, "message", "盖房失败"));
        }
    }

    @PostMapping("/use-skill")
    public ResponseEntity<?> useSkill(@RequestBody Map<String, String> request) {
        String username = request.get("username");
        String targetUsername = request.get("targetUsername");

        if (username == null || username.isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of("success", false, "message", "用户名不能为空"));
        }

        boolean success = gameService.useSkill(username, targetUsername);
        if (success) {
            return ResponseEntity.ok(Map.of("success", true, "message", "技能使用成功"));
        } else {
            return ResponseEntity.badRequest().body(Map.of("success", false, "message", "技能使用失败"));
        }
    }

    @PostMapping("/use-item")
    public ResponseEntity<?> useItem(@RequestBody Map<String, Object> request) {
        String username = (String) request.get("username");
        Integer itemId = (Integer) request.get("itemId");
        String targetUsername = (String) request.get("targetUsername");
        Integer diceValue = (Integer) request.get("diceValue");

        if (username == null || username.isEmpty() || itemId == null) {
            return ResponseEntity.badRequest().body(Map.of("success", false, "message", "参数不完整"));
        }

        boolean success = gameService.useItem(username, itemId, targetUsername, diceValue != null ? diceValue : 0);
        if (success) {
            return ResponseEntity.ok(Map.of("success", true, "message", "道具使用成功"));
        } else {
            return ResponseEntity.badRequest().body(Map.of("success", false, "message", "道具使用失败"));
        }
    }

    @PostMapping("/sell-land")
    public ResponseEntity<?> sellLand(@RequestBody Map<String, Object> request) {
        String username = (String) request.get("username");
        Integer cellIndex = (Integer) request.get("cellIndex");

        if (username == null || username.isEmpty() || cellIndex == null) {
            return ResponseEntity.badRequest().body(Map.of("success", false, "message", "参数不完整"));
        }

        boolean success = gameService.sellLand(username, cellIndex);
        if (success) {
            return ResponseEntity.ok(Map.of("success", true, "message", "变卖土地成功"));
        } else {
            return ResponseEntity.badRequest().body(Map.of("success", false, "message", "变卖土地失败"));
        }
    }

    @PostMapping("/end-turn")
    public ResponseEntity<?> endTurn(@RequestBody Map<String, String> request) {
        String username = request.get("username");

        if (username == null || username.isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of("success", false, "message", "用户名不能为空"));
        }

        // 这个功能在rollDice中自动处理
        return ResponseEntity.ok(Map.of("success", true, "message", "回合结束"));
    }

    @PostMapping("/surrender")
    public ResponseEntity<?> surrender(@RequestBody Map<String, String> request) {
        String username = request.get("username");

        if (username == null || username.isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of("success", false, "message", "用户名不能为空"));
        }

        boolean success = gameService.surrender(username);
        if (success) {
            return ResponseEntity.ok(Map.of("success", true, "message", "投降成功"));
        } else {
            return ResponseEntity.badRequest().body(Map.of("success", false, "message", "投降失败"));
        }
    }

    @GetMapping("/room/{username}")
    public ResponseEntity<?> getRoom(@PathVariable String username) {
        GameRoom room = gameService.getPlayerRoom(username);
        if (room != null) {
            return ResponseEntity.ok(room);
        } else {
            return ResponseEntity.notFound().build();
        }
    }

    @PostMapping("/heartbeat")
    public ResponseEntity<?> heartbeat(@RequestBody Map<String, String> request) {
        String username = request.get("username");

        if (username == null || username.isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of("success", false, "message", "用户名不能为空"));
        }

        gameService.updatePlayerOnlineStatus(username, true);
        return ResponseEntity.ok(Map.of("success", true));
    }
}
