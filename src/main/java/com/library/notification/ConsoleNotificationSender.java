package com.library.notification;

import com.library.model.Member;

/**
 * Notification sender that writes messages to standard output.
 */
public class ConsoleNotificationSender implements NotificationSender {

    @Override
    public void send(Member recipient, String message) {
        String name = recipient != null ? recipient.getName() : "Member";
        System.out.println("[Notification -> " + name + "] " + message);
    }
}
