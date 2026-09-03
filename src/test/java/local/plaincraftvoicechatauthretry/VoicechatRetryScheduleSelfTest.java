package local.plaincraftvoicechatauthretry;

public final class VoicechatRetryScheduleSelfTest {
    private VoicechatRetryScheduleSelfTest() {
    }

    public static void main(String[] arguments) {
        require(!RetrySchedule.due(10L, 0L),
                "zero deadline must disable retries");
        require(!RetrySchedule.due(99L, 100L),
                "retry must wait until its deadline");
        require(RetrySchedule.due(100L, 100L),
                "retry must run at its deadline");
        require(RetrySchedule.due(101L, 100L),
                "retry must run after its deadline");
        System.out.println("VoicechatRetryScheduleSelfTest passed");
    }

    private static void require(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
    }
}
