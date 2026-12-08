package vn.restauranthub.modules.notification.channel;

public interface NotificationChannel {

    String channelType();

    void send(NotificationPayload payload);

    record NotificationPayload(String destination, String title, String message, String referenceType, Long referenceId) {
    }
}
