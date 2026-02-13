package com.richgame.websocket;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.richgame.model.GameRoom;
import com.richgame.service.GameService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;

import java.io.IOException;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class GameWebSocketHandler extends TextWebSocketHandler {

    @Autowired
    @Lazy
    private GameService gameService;

    @Autowired
    private ObjectMapper objectMapper;

    private final Map<String, WebSocketSession> sessions = new ConcurrentHashMap<>();

    @Override
    public void afterConnectionEstablished(WebSocketSession session) throws Exception {
        String username = getUsernameFromSession(session);
        if (username != null) {
            sessions.put(username, session);
            gameService.updatePlayerOnlineStatus(username, true);
            broadcastRoomUpdate(username);
        }
    }

    @Override
    protected void handleTextMessage(WebSocketSession session, TextMessage message) throws Exception {
        String payload = message.getPayload();
        Map<String, Object> data = objectMapper.readValue(payload, Map.class);

        String type = (String) data.get("type");
        String username = (String) data.get("username");

        switch (type) {
            case "heartbeat":
                gameService.updatePlayerOnlineStatus(username, true);
                sendToUser(username, Map.of("type", "heartbeat", "success", true));
                break;
            case "join_room":
                broadcastRoomUpdate(username);
                break;
        }
    }

    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) throws Exception {
        String username = getUsernameFromSession(session);
        if (username != null) {
            // 先移除会话
            sessions.remove(username);
            // 更新玩家在线状态
            gameService.updatePlayerOnlineStatus(username, false);
            // 异步广播房间更新,避免在连接关闭回调中立即发送消息
            asyncBroadcastRoomUpdate(username);
        }
    }

    @Override
    public void handleTransportError(WebSocketSession session, Throwable exception) throws Exception {
        String username = getUsernameFromSession(session);
        if (username != null) {
            // 先移除会话
            sessions.remove(username);
            // 更新玩家在线状态
            gameService.updatePlayerOnlineStatus(username, false);
            // 异步广播房间更新,避免在错误处理回调中立即发送消息
            asyncBroadcastRoomUpdate(username);
        }
    }

    @Async
    private void asyncBroadcastRoomUpdate(String username) {
        try {
            Thread.sleep(100); // 延迟100ms,确保连接完全关闭
            broadcastRoomUpdate(username);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    private String getUsernameFromSession(WebSocketSession session) {
        String query = session.getUri().getQuery();
        if (query != null) {
            String[] params = query.split("&");
            for (String param : params) {
                String[] keyValue = param.split("=");
                if (keyValue.length == 2 && keyValue[0].equals("username")) {
                    return keyValue[1];
                }
            }
        }
        return null;
    }

    public void broadcastRoomUpdate(String username) {
        GameRoom room = gameService.getPlayerRoom(username);
        if (room != null) {
            // 向房间内所有用户发送更新
            for (var player : room.getPlayers()) {
                sendToUser(player.getUsername(), Map.of(
                        "type", "room_update",
                        "room", room
                ));
            }
        }
    }

    private void sendToUser(String username, Object message) {
        WebSocketSession session = sessions.get(username);
        if (session != null && session.isOpen()) {
            try {
                synchronized (session) {
                    if (session.isOpen()) {
                        String jsonMessage = objectMapper.writeValueAsString(message);
                        session.sendMessage(new TextMessage(jsonMessage));
                    }
                }
            } catch (IOException e) {
                // 发送失败,移除会话
                sessions.remove(username);
                gameService.updatePlayerOnlineStatus(username, false);
                System.err.println("发送消息失败,移除会话: " + username + ", 错误: " + e.getMessage());
            } catch (IllegalStateException e) {
                // WebSocket状态异常,移除会话
                sessions.remove(username);
                gameService.updatePlayerOnlineStatus(username, false);
                System.err.println("WebSocket状态异常,移除会话: " + username + ", 错误: " + e.getMessage());
            }
        }
    }
}
