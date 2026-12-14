public class SmsNotification extends MessageNotification {
    private String text;

    public SmsNotification(String recipientId, String senderNumber, String _text) {
        super(recipientId, senderNumber);
        text = _text;
    }

    public String getSenderNumber() { return senderNumber; }
    public String getText() { return text; }

    @Override
    public NotificationChannel getChannel() { return NotificationChannel.SMS; }

    @Override
    public String getDisplayText() {
        return "Нове SMS від " + senderNumber + ": " + text;
    }

    @Override
    public void deliver() {
        System.out.println("Відправка SMS на номер " + recipientId + "...");
    }
}
