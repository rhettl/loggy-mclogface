package io.github.rhettl.loggy.internal;

import org.slf4j.LoggerFactory;

import java.util.function.BiConsumer;
import java.util.function.Predicate;

/** An optional notification must never prevent the normal chat response. */
final class ReportDelivery {
    private ReportDelivery() {}

    static <P> void notify(P player, String url, Predicate<P> supports, BiConsumer<P, ReportReadyPayload> send) {
        if (player == null) return;
        try {
            if (supports.test(player)) send.accept(player, new ReportReadyPayload(url));
        } catch (RuntimeException failure) {
            LoggerFactory.getLogger("Loggy").debug("Could not send Loggy clipboard notification", failure);
        }
    }
}
