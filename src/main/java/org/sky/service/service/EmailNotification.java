
package org.sky.service.service;

import lombok.extern.java.Log;

@Log
public class EmailNotification implements NotificationService {

    @Override
    public void sendNotification(String recipient, String message) {

        log.info("[EMAIL] To: " + recipient
                + " | Message: " + message);
    }
}
