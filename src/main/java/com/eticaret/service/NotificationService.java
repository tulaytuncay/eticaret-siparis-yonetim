package com.eticaret.service;

import com.eticaret.dao.NotificationDao;
import com.eticaret.model.Notification;
import com.eticaret.model.User;

import java.util.List;

public class NotificationService {

    private final NotificationDao notificationDao;

    public NotificationService(NotificationDao notificationDao) {
        this.notificationDao = notificationDao;
    }

    public List<Notification> listMine(User user) {
        AuthorizationGuard.requireLoggedIn(user);
        return notificationDao.findByUser(user.getId());
    }

    public int countUnread(User user) {
        return notificationDao.countUnread(user.getId());
    }

    public void markAllRead(User user) {
        notificationDao.markAllRead(user.getId());
    }
}
