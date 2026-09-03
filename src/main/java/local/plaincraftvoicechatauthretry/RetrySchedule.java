package local.plaincraftvoicechatauthretry;

final class RetrySchedule {
    private RetrySchedule() {
    }

    static boolean due(long now, long deadline) {
        return deadline > 0L && now - deadline >= 0L;
    }
}
