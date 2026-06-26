package pt.ipp.isep.dei.repository;

import pt.ipp.isep.dei.domain.notification.Notification;
import pt.ipp.isep.dei.domain.user.User;

import java.io.Serial;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class NotificationRepository implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private final List<Notification> notifications = new ArrayList<>();

    public Notification save(Notification notification) {
        if (notification == null) throw new IllegalArgumentException("Notification cannot be null.");
        notifications.add(notification);
        return notification;
    }

    public List<Notification> findByUser(User user) {
        if (user == null) throw new IllegalArgumentException("User cannot be null.");
        return notifications.stream()
                .filter(n -> user.equals(n.getRecipient()))
                .sorted((a, b) -> b.getCreatedAt().compareTo(a.getCreatedAt()))
                .collect(Collectors.toList());
    }

    public long countUnreadByUser(User user) {
        if (user == null) return 0;
        return findByUser(user).stream().filter(n -> !n.isRead()).count();
    }

    /**
     * Removes a single notification.
     *
     * @param notification notification to remove
     */
    public void delete(Notification notification) {
        if (notification == null) throw new IllegalArgumentException("Notification cannot be null.");
        notifications.remove(notification);
    }

    /**
     * Removes every notification addressed to the given user.
     *
     * @param user recipient whose notifications will be cleared
     */
    public void deleteByUser(User user) {
        if (user == null) throw new IllegalArgumentException("User cannot be null.");
        notifications.removeIf(n -> user.equals(n.getRecipient()));
    }
}
