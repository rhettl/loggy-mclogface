package io.github.rhettl.loggy.internal;

import net.minecraft.server.level.ServerPlayer;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.List;

final class LoggyPlatform {
    private LoggyPlatform() {}

    static void addVersions(List<String> lines) {
        lines.add("NeoForge: " + version("neoforge"));
        lines.add("Loggy: " + version("loggy"));
    }

    private static String version(String id) {
        return ModList.get().getModContainerById(id)
                .map(mod -> mod.getModInfo().getVersion().toString()).orElse("unknown");
    }

    static void addMods(List<String> lines) {
        LoadedMod.appendInventory(lines, ModList.get().getMods().stream()
                .map(mod -> new LoadedMod(mod.getModId(), mod.getDisplayName(), mod.getVersion().toString())));
    }

    static boolean canSend(ServerPlayer player) {
        return player.connection.hasChannel(ReportReadyPayload.TYPE);
    }

    static void send(ServerPlayer player, ReportReadyPayload payload) {
        PacketDistributor.sendToPlayer(player, payload);
    }
}
