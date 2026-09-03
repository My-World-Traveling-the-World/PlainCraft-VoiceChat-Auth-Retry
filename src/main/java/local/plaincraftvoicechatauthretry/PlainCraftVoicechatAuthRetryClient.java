package local.plaincraftvoicechatauthretry;

import de.maxhenkel.voicechat.Voicechat;
import de.maxhenkel.voicechat.intercompatibility.ClientCompatibilityManager;
import de.maxhenkel.voicechat.net.ClientServerNetManager;
import de.maxhenkel.voicechat.net.RequestSecretPacket;
import de.maxhenkel.voicechat.voice.client.ClientManager;
import de.maxhenkel.voicechat.voice.client.ClientVoicechat;
import net.fabricmc.api.ClientModInitializer;

public final class PlainCraftVoicechatAuthRetryClient implements ClientModInitializer {
    private static final long RETRY_INTERVAL_NANOS = 5_000_000_000L;
    private static ClientVoicechat observedClient;
    private static long nextRetryNanos;
    private static int retryCount;

    @Override
    public void onInitializeClient() {
        ClientCompatibilityManager.INSTANCE.onClientTick(
                PlainCraftVoicechatAuthRetryClient::onClientTick);
        Voicechat.LOGGER.info("PlainCraft EasyAuth voice handshake retry enabled (interval=5s)");
    }

    private static void onClientTick() {
        ClientVoicechat client = ClientManager.getClient();
        if (client == null) {
            reset();
            return;
        }
        long now = System.nanoTime();
        if (client != observedClient) {
            observedClient = client;
            nextRetryNanos = now + RETRY_INTERVAL_NANOS;
            retryCount = 0;
            return;
        }
        if (client.getConnection() != null) {
            nextRetryNanos = 0L;
            retryCount = 0;
            return;
        }
        if (!RetrySchedule.due(now, nextRetryNanos)) {
            return;
        }
        retryCount++;
        nextRetryNanos = now + RETRY_INTERVAL_NANOS;
        Voicechat.LOGGER.info(
                "EasyAuth compatibility retry {}: resending voice chat secret request",
                retryCount);
        ClientServerNetManager.sendToServer(
                new RequestSecretPacket(Voicechat.COMPATIBILITY_VERSION));
    }

    private static void reset() {
        observedClient = null;
        nextRetryNanos = 0L;
        retryCount = 0;
    }
}
