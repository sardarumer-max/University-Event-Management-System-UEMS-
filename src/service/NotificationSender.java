package service;

import model.Notification;

/**
 * DIP: Abstraction for sending notifications (EmailNotification, SMSNotification, etc.).
 * RegistrationService depends on this interface instead of printing directly to System.out.
 */
public interface NotificationSender {

    boolean send(Notification notification);

    String getLastMessage();

    String getDeliveryLog();
}
