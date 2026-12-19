package io.github.rhettl.loggy.client;

import io.github.rhettl.loggy.internal.ReportReadyPayload;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;

/** Optional client companion. */
public final class LoggyClient implements ClientModInitializer {
    @Override public void onInitializeClient() {
        ClientPlayNetworking.registerGlobalReceiver(ReportReadyPayload.TYPE,
                (payload, context) -> ReportClipboard.copy(payload.url()));
    }
}
