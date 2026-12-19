package io.github.rhettl.loggy.internal;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.jar.JarFile;

import static org.junit.jupiter.api.Assertions.*;

class DistributionTest {
    @Test void packageContainsOnlyItsLoaderAndOneNestedMclogsApi() throws IOException {
        boolean fabric = System.getProperty("loggy.loader").equals("fabric");
        try (var jar = new JarFile(System.getProperty("loggy.jar"))) {
            String metadata = fabric ? "fabric.mod.json" : "META-INF/neoforge.mods.toml";
            assertNull(jar.getEntry(fabric ? "META-INF/neoforge.mods.toml" : "fabric.mod.json"));
            String descriptor = new String(jar.getInputStream(jar.getEntry(metadata)).readAllBytes(), StandardCharsets.UTF_8);
            assertFalse(descriptor.contains("${version}"));
            assertFalse(descriptor.contains("architectury"));
            String root = "io/github/rhettl/loggy/";
            assertNotNull(jar.getEntry(root + "LoggyMod.class"));
            assertNotNull(jar.getEntry(root + "client/ReportClipboard.class"));
            assertEquals(fabric, jar.getEntry(root + "client/LoggyClient.class") != null);
            var nested = jar.stream().filter(e -> e.getName().endsWith(".jar")).toList();
            assertEquals(1, nested.size(), nested.toString());
            String index = fabric ? descriptor : new String(jar.getInputStream(
                    jar.getEntry("META-INF/jarjar/metadata.json")).readAllBytes(), StandardCharsets.UTF_8);
            assertTrue(index.contains(nested.getFirst().getName()));
            try (var api = new java.util.jar.JarInputStream(jar.getInputStream(nested.getFirst()))) {
                for (var entry = api.getNextEntry(); entry != null; entry = api.getNextEntry()) {
                    if (entry.getName().equals("gs/mclo/api/MclogsClient.class")) return;
                }
                fail("Missing nested mclo.gs API");
            }
        }
    }
}
