package service;

import model.Notification;

/**
 * In-memory NotificationSender implementation for desktop/GUI execution.
 * Calls notification.send() polymorphically and records formatted delivery logs.
 */
public class InMemoryNotificationSender implements NotificationSender {

    private String lastMessage = "";
    private StringBuilder log = new StringBuilder();

    @Override
    public boolean send(Notification notification) {
        if (notification == null) {
            return false;
        }
        boolean delivered = notification.send();
        if (delivered) {
            lastMessage = notification.getFormattedContent();
            if (log.length() > 0) {
                log.append("\n");
            }
            log.append(lastMessage);
        }
        return delivered;
    }

    @Override
    public String getLastMessage() {
        return lastMessage;
    }

    @Override
    public String getDeliveryLog() {
        return log.toString();
    }
}
