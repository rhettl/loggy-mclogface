package io.github.rhettl.loggy;

import io.github.rhettl.loggy.api.Loggy;
import io.github.rhettl.loggy.client.ReportClipboard;
import io.github.rhettl.loggy.internal.LoggyCommands;
import io.github.rhettl.loggy.internal.ReportReadyPayload;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.server.ServerStartingEvent;
import net.neoforged.neoforge.event.server.ServerStoppingEvent;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

@Mod("loggy")
public final class LoggyMod {
    public LoggyMod(IEventBus bus) {
        bus.addListener(LoggyMod::registerPayloads);
        NeoForge.EVENT_BUS.addListener((RegisterCommandsEvent event) ->
                LoggyCommands.register(event.getDispatcher()));
        NeoForge.EVENT_BUS.addListener((ServerStartingEvent event) -> Loggy.registry().freeze());
        NeoForge.EVENT_BUS.addListener((ServerStoppingEvent event) -> LoggyCommands.serverStopping(event.getServer()));
    }

    private static void registerPayloads(RegisterPayloadHandlersEvent event) {
        // Only the clientbound handler resolves the client class. Vanilla clients use the chat link.
        event.registrar("1").optional().playToClient(ReportReadyPayload.TYPE, ReportReadyPayload.CODEC,
                (payload, context) -> ReportClipboard.copy(payload.url()));
    }
}
