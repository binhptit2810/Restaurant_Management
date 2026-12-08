package vn.restauranthub.common.websocket;

import static org.assertj.core.api.Assertions.assertThat;

import java.lang.reflect.Type;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpHeaders;
import org.springframework.messaging.converter.MappingJackson2MessageConverter;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.messaging.simp.stomp.StompFrameHandler;
import org.springframework.messaging.simp.stomp.StompHeaders;
import org.springframework.messaging.simp.stomp.StompSession;
import org.springframework.messaging.simp.stomp.StompSessionHandlerAdapter;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.web.socket.WebSocketHttpHeaders;
import org.springframework.web.socket.client.standard.StandardWebSocketClient;
import org.springframework.web.socket.messaging.WebSocketStompClient;
import vn.restauranthub.common.security.JwtTokenService;
import vn.restauranthub.common.security.Role;
import vn.restauranthub.support.TestcontainersConfiguration;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
@Import(TestcontainersConfiguration.class)
class WebSocketStompIntegrationTest {

    @LocalServerPort
    private int port;

    @Autowired
    private JwtTokenService jwtTokenService;

    @Autowired
    private SimpMessagingTemplate messagingTemplate;

    @Test
    void authenticatesJwtOnConnectAndReceivesMessageOnKitchenTopic() throws Exception {
        String chefToken = jwtTokenService.generateAccessToken(99L, "chef_ws", Set.of(Role.CHEF));

        WebSocketStompClient stompClient = new WebSocketStompClient(new StandardWebSocketClient());
        stompClient.setMessageConverter(new MappingJackson2MessageConverter());

        StompHeaders connectHeaders = new StompHeaders();
        connectHeaders.add(HttpHeaders.AUTHORIZATION, "Bearer " + chefToken);

        String wsUrl = "ws://localhost:" + port + "/ws";
        StompSession session = stompClient
                .connectAsync(wsUrl, new WebSocketHttpHeaders(), connectHeaders, new StompSessionHandlerAdapter() {})
                .get(5, TimeUnit.SECONDS);

        try {
            assertThat(session.isConnected()).isTrue();

            CompletableFuture<Map<String, Object>> received = new CompletableFuture<>();
            session.subscribe(WebSocketTopics.KITCHEN_TOPIC, new StompFrameHandler() {
                @Override
                public Type getPayloadType(StompHeaders headers) {
                    return Map.class;
                }

                @Override
                @SuppressWarnings("unchecked")
                public void handleFrame(StompHeaders headers, Object payload) {
                    received.complete((Map<String, Object>) payload);
                }
            });

            // Small pause to let STOMP SUBSCRIBE register on SimpleBroker before broadcasting
            Thread.sleep(150);
            messagingTemplate.convertAndSend(
                    WebSocketTopics.KITCHEN_TOPIC,
                    Map.of("event", "TICKET_CREATED", "orderCode", "ORD-WS-01"));

            Map<String, Object> message = received.get(5, TimeUnit.SECONDS);
            assertThat(message)
                    .containsEntry("event", "TICKET_CREATED")
                    .containsEntry("orderCode", "ORD-WS-01");
        } finally {
            session.disconnect();
            stompClient.stop();
        }
    }
}
