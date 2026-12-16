
package org.sky.service.service;

public class SmsNotification implements NotificationService {

    @Override
    public void sendNotification(String recipient, String message) {
        System.out.println("[SMS] To: " + recipient);
        System.out.println("Message: " + message);
    }
}
