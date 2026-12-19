package io.github.rhettl.loggy.client;

import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class ReportClipboard {
    private static final Logger LOGGER = LoggerFactory.getLogger("Loggy");

    private ReportClipboard() {}

    public static void copy(String url) {
        Minecraft client = Minecraft.getInstance();
        if (client.player == null) return;
        try {
            client.keyboardHandler.setClipboard(url);
            client.player.displayClientMessage(Component.literal("Loggy report link copied to clipboard."), false);
        } catch (RuntimeException clipboardFailure) {
            LOGGER.debug("Could not copy Loggy report link", clipboardFailure);
            client.player.displayClientMessage(Component.literal("Clipboard copy failed; use the report's [copy] button."), false);
        }
    }
}
