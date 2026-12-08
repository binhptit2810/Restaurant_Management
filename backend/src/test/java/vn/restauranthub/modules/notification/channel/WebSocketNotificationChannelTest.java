package vn.restauranthub.modules.notification.channel;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

import org.junit.jupiter.api.Test;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import vn.restauranthub.modules.notification.channel.NotificationChannel.NotificationPayload;

class WebSocketNotificationChannelTest {

    @Test
    void delegatesNotificationPayloadToSimpMessagingTemplate() {
        SimpMessagingTemplate template = mock(SimpMessagingTemplate.class);
        WebSocketNotificationChannel channel = new WebSocketNotificationChannel(template);
        NotificationPayload payload = new NotificationPayload(
                "/topic/kitchen", "New ticket", "Gà rán giòn cay x2", "ORDER", 42L);

        channel.send(payload);

        assertThat(channel.channelType()).isEqualTo("WEBSOCKET");
        verify(template).convertAndSend("/topic/kitchen", payload);
    }
}
