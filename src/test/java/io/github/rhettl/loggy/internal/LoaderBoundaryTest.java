package io.github.rhettl.loggy.internal;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class LoaderBoundaryTest {
    private static final String LINK = "https://mclo.gs/AbC123";

    @Test void consoleAndUnsupportedPlayersNeverReceivePackets() {
        ReportDelivery.notify(null, LINK, player -> fail("console probed"), (player, payload) -> fail());
        ReportDelivery.notify("vanilla", LINK, player -> false, (player, payload) -> fail());
    }

    @Test void onlyRequesterReceivesValidatedLinkOnce() {
        var sent = new ArrayList<String>();
        ReportDelivery.notify("admin", LINK, "admin"::equals,
                (player, payload) -> sent.add(player + " " + payload.url()));
        assertEquals(List.of("admin " + LINK), sent);
    }

    @Test void failuresDoNotInterruptChatFallback() {
        ReportDelivery.notify("admin", LINK, player -> { throw new IllegalStateException(); },
                (player, payload) -> fail());
        ReportDelivery.notify("admin", LINK, player -> true,
                (player, payload) -> { throw new IllegalStateException(); });
        ReportDelivery.notify("admin", "https://example.com/", player -> true,
                (player, payload) -> fail("untrusted link"));
    }

    @Test void inventoryOrderAndFormatAreIndependentOfLoaderOrder() {
        var lines = new ArrayList<String>();
        LoadedMod.appendInventory(lines, java.util.stream.Stream.of(
                new LoadedMod("z", "First display name", "1.0-beta"),
                new LoadedMod("a", "Last display name", "2")));
        assertEquals(List.of("- a | Last display name | 2", "- z | First display name | 1.0-beta"), lines);
    }
}
