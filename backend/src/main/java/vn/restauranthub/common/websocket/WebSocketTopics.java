package vn.restauranthub.common.websocket;

public final class WebSocketTopics {

    public static final String KITCHEN_TOPIC = "/topic/kitchen";

    // TODO(kitchen,notification): Add /topic/orders/{id}, /topic/reception, and
    // /topic/waiter publishers, xem docs/architecture.md

    private WebSocketTopics() {
    }
}
