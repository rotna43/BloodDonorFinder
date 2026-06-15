package com.bloodfinder.service;

import com.bloodfinder.dao.NotificationDAO;
import com.bloodfinder.model.Notification;

import java.util.List;

public class NotificationService {
    private final NotificationDAO notificationDAO = new NotificationDAO();

    public boolean createNotification(Notification notification) {
        return notificationDAO.createNotification(notification);
    }

    public List<Notification> getNotificationsForDonor(int donorId) {
        return notificationDAO.getNotificationsForDonor(donorId);
    }

    public boolean markAsRead(int notificationId) {
        return notificationDAO.markAsRead(notificationId);
    }

    public int getUnreadCountForDonor(int donorId) {
        return notificationDAO.getUnreadCountForDonor(donorId);
    }
}
