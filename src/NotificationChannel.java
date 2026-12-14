public enum NotificationChannel {
    SMS("SMS", 0.50, 160),
    PUSH("Push", 0.00, 1000);

    private final String displayName;
    private final double costPerSegment;   // ціна одного сегмента (грн)
    private final int maxSegmentLength;    // максимум символів в одному сегменті

    NotificationChannel(String displayName, double costPerSegment, int maxSegmentLength) {
        this.displayName = displayName;
        this.costPerSegment = costPerSegment;
        this.maxSegmentLength = maxSegmentLength;
    }

    public String getDisplayName() { return displayName; }
    public double getCostPerSegment() { return costPerSegment; }
    public int getMaxSegmentLength() { return maxSegmentLength; }

    public int segmentsFor(String text) {
        int len = text == null ? 0 : text.length();
        return Math.max(1, (int) Math.ceil(len / (double) maxSegmentLength));
    }

    public double costFor(String text) {
        return segmentsFor(text) * costPerSegment;
    }
}
