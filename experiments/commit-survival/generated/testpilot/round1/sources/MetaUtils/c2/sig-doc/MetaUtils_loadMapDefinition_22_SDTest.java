package com.cedarsoftware.io;

import com.cedarsoftware.io.MetaUtils;
import org.junit.Test;

import java.io.IOException;
import java.io.PrintWriter;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;

import static org.junit.Assert.*;

public class MetaUtils_loadMapDefinition_22_SDTest {

    @Test
    public void testLoadMapDefinition() throws IOException {
        // ----- arrange -------------------------------------------------------
        // Create a temporary directory that will act as a class‑path root.
        Path tempDir = Files.createTempDirectory("metautils-test-");
        // The resource name we will ask MetaUtils to load.
        String resourceName = "testMap.properties";

        // Write a simple properties‑style file into the temporary directory.
        Path propFile = tempDir.resolve(resourceName);
        try (PrintWriter out = new PrintWriter(Files.newBufferedWriter(propFile))) {
            out.println("# This is a comment and should be ignored");
            out.println("  key1 = value1   ");          // leading/trailing spaces
            out.println("key2=value2");                // no spaces
            out.println("key3 = value with spaces");  // value contains spaces
            out.println("");                           // blank line
            out.println("# another comment");
        }

        // Install a URLClassLoader that points at the temporary directory.
        // MetaUtils.loadMapDefinition uses the context class loader (or its own
        // class loader) to locate resources, so we replace the context loader
        // for the duration of the test.
        ClassLoader original = Thread.currentThread().getContextClassLoader();
        URLClassLoader testLoader = new URLClassLoader(new URL[]{tempDir.toUri().toURL()}, original);
        Thread.currentThread().setContextClassLoader(testLoader);

        try {
            // ----- act ---------------------------------------------------------
            Map<String, String> result = MetaUtils.loadMapDefinition(resourceName);

            // ----- assert ------------------------------------------------------
            assertNotNull("Resulting map must not be null", result);
            assertEquals("Map should contain exactly three entries", 3, result.size());
            assertEquals("value1", result.get("key1"));
            assertEquals("value2", result.get("key2"));
            assertEquals("value with spaces", result.get("key3"));
        } finally {
            // ----- cleanup ------------------------------------------------------
            Thread.currentThread().setContextClassLoader(original);
            // Delete temporary files (best‑effort; ignore failures)
            try {
                Files.deleteIfExists(propFile);
                Files.deleteIfExists(tempDir);
            } catch (Throwable ignored) {
            }
        }
    }
}
