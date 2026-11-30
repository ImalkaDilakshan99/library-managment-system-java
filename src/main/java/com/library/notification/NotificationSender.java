package com.library.notification;

import com.library.model.Member;

/**
 * Abstraction for sending notifications to library members.
 */
public interface NotificationSender {

    void send(Member recipient, String message);
}
