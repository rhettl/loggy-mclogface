package io.github.rhettl.loggy.internal;

import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.server.level.ServerPlayer;

import java.util.List;

final class LoggyPlatform {
    private LoggyPlatform() {}

    static void addVersions(List<String> lines) {
        lines.add("Fabric Loader: " + FabricLoader.getInstance().getModContainer("fabricloader")
                .map(c -> c.getMetadata().getVersion().getFriendlyString()).orElse("unknown"));
        lines.add("Loggy: " + FabricLoader.getInstance().getModContainer("loggy")
                .map(c -> c.getMetadata().getVersion().getFriendlyString()).orElse("unknown"));
    }

    static void addMods(List<String> lines) {
        LoadedMod.appendInventory(lines, FabricLoader.getInstance().getAllMods().stream()
                .map(mod -> mod.getMetadata())
                .map(meta -> new LoadedMod(meta.getId(), meta.getName(), meta.getVersion().getFriendlyString())));
    }

    static boolean canSend(ServerPlayer player) {
        return ServerPlayNetworking.canSend(player, ReportReadyPayload.TYPE);
    }

    static void send(ServerPlayer player, ReportReadyPayload payload) {
        ServerPlayNetworking.send(player, payload);
    }
}
