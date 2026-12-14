public abstract class Notification implements Deliverable, Displayable {
    protected String recipientId;
    protected long timestamp;

    public Notification(String recipientId) {
        this.recipientId = recipientId;
        this.timestamp = System.currentTimeMillis();
    }

    public String getRecipientId() {
        return recipientId;
    }

    public abstract NotificationChannel getChannel();

    public double getCost() {
        return getChannel().costFor(getDisplayText());
    }

    @Override
    public String toString() {
        return getClass().getSimpleName() + "{канал=" + getChannel().getDisplayName()
                + ", отримувач=" + recipientId + "}";
    }
}
