package com.sky.websocket;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.websocket.OnClose;
import javax.websocket.OnMessage;
import javax.websocket.OnOpen;
import javax.websocket.Session;
import javax.websocket.server.PathParam;
import javax.websocket.server.ServerEndpoint;
import java.util.Collection;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
@ServerEndpoint("/ws/{sid}")
@Slf4j
public class WebSocketServer {

    // For every new client connection, the WebSocket container creates a new WebSocketServer instance,
    // so the map must be static for message pushes to work
    private final static Map<String, Session> SESSIONS = new ConcurrentHashMap<>();

    @OnOpen
    public void onOpen(Session session, @PathParam("sid") String sid) {
        // Maps sid
        SESSIONS.put(sid, session);
        log.info("Connection opened, sessionId=" + session.getId());
    }

    @OnMessage
    public void onMessage(String message, @PathParam("sid") String sid) {
        log.info("Received from client " + sid + ", message: " + message);
    }

    @OnClose
    public void onClose(@PathParam("sid") String sid)  {
        log.info("Connection closed:" + sid);
        SESSIONS.remove(sid);
    }

    public void sendToAllClient(String message) {
        Collection<Session> session = SESSIONS.values();
        for (Session s : session) {
            try {
                //Server sends a message to the client
                log.info("Push message: " + message);
                s.getBasicRemote().sendText(message);
                log.info("Message pushed successfully");
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }
}
