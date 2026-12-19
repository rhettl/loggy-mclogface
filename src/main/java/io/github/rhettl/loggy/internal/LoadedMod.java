package io.github.rhettl.loggy.internal;

import java.util.Comparator;
import java.util.List;
import java.util.stream.Stream;

record LoadedMod(String id, String name, String version) {
    static void appendInventory(List<String> lines, Stream<LoadedMod> mods) {
        mods.sorted(Comparator.comparing(LoadedMod::id))
                .forEach(mod -> lines.add("- " + mod.id + " | " + mod.name + " | " + mod.version));
    }
}
