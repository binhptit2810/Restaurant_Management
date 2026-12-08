package vn.restauranthub.modules.notification.channel;

import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Component;

@Component
public class WebSocketNotificationChannel implements NotificationChannel {

    private final SimpMessagingTemplate messagingTemplate;

    public WebSocketNotificationChannel(SimpMessagingTemplate messagingTemplate) {
        this.messagingTemplate = messagingTemplate;
    }

    @Override
    public String channelType() {
        return "WEBSOCKET";
    }

    @Override
    public void send(NotificationPayload payload) {
        if (payload.destination() == null || payload.destination().isBlank()) {
            throw new IllegalArgumentException("WebSocket notification destination is required");
        }
        messagingTemplate.convertAndSend(payload.destination(), payload);
    }
}
