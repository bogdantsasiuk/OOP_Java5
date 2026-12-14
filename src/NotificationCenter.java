import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

public class NotificationCenter {
    private String centerName;
    private List<Notification> notifications;

    public NotificationCenter(String centerName) {
        this.centerName = centerName;
        this.notifications = new ArrayList<>();
    }

    public void addNotification(Notification notification) {
        this.notifications.add(notification);
    }

    public List<Notification> getNotifications() {
        return Collections.unmodifiableList(notifications);
    }

    public void processAllNotifications() {
        System.out.println("=== " + centerName + ": Обробка черги повідомлень ===");
        for (Notification n : notifications) {
            System.out.println("Екран телефону показує:");
            System.out.println(n.getDisplayText());
            System.out.println("Системна дія:");
            n.deliver();
            System.out.println("-------------------------");
        }
    }

    public String describe(Notification n) {
        return switch (n) {
            case EmergencyAlert e -> "ЕКСТРЕНЕ (рівень " + e.getSeverityLevel() + ") для " + e.getRecipientId();
            case PushNotification p -> "Push для " + p.getRecipientId();
            case SmsNotification s -> "SMS від " + s.getSenderNumber() + " для " + s.getRecipientId();
            default -> "Невідоме сповіщення: " + n;
        };
    }

    public void printStatistics() {
        System.out.println("=== Статистика сповіщень: " + centerName + " ===");
        Map<NotificationChannel, Integer> counts = new EnumMap<>(NotificationChannel.class);
        Map<NotificationChannel, Double> costs = new EnumMap<>(NotificationChannel.class);
        int emergencies = 0;

        for (Notification n : notifications) {
            counts.merge(n.getChannel(), 1, Integer::sum);
            costs.merge(n.getChannel(), n.getCost(), Double::sum);
            if (n instanceof EmergencyAlert alert && alert.getSeverityLevel() >= 3) {
                emergencies++;
            }
            System.out.println(" - " + describe(n));
        }

        for (NotificationChannel ch : NotificationChannel.values()) {
            String note = switch (ch) {
                case SMS -> "платний канал";
                case PUSH -> "безкоштовний канал";
            };
            System.out.printf("%s: %d шт., вартість %.2f грн (%s)%n",
                    ch.getDisplayName(), counts.getOrDefault(ch, 0), costs.getOrDefault(ch, 0.0), note);
        }
        System.out.println("Критичних екстрених сповіщень (рівень >= 3): " + emergencies);
    }
}
