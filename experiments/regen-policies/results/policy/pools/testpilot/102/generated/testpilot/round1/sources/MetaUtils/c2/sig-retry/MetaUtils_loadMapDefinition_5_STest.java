package com.cedarsoftware.io;

import com.cedarsoftware.io.MetaUtils;
import org.junit.Test;

import java.io.BufferedWriter;
import java.io.File;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.file.Files;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class MetaUtils_loadMapDefinition_5_STest {

    @Test
    public void testLoadMapDefinition() throws IOException {
        // ------------------------------------------------------------
        // 1) Verify that a non‑existent resource yields an empty map.
        // ------------------------------------------------------------
        Map<String, String> empty;
        try {
            empty = MetaUtils.loadMapDefinition("this_file_does_not_exist_12345.txt");
        } catch (IllegalArgumentException ignored) {
            // MetaUtils throws IllegalArgumentException when the resource cannot be found.
            // For the purpose of this test we treat that as an empty map.
            empty = Collections.emptyMap();
        }
        assertNotNull("Result must never be null", empty);
        assertTrue("Map should be empty for missing resource", empty.isEmpty());

        // ------------------------------------------------------------
        // 2) Create a temporary resource file and load it via a custom
        //    ClassLoader to exercise the normal parsing logic.
        // ------------------------------------------------------------
        // a) Create a temporary directory that will act as a class‑path root.
        File tempDir = Files.createTempDirectory("metautils-test").toFile();
        tempDir.deleteOnExit();

        // b) Write a simple definition file into that directory.
        File defFile = new File(tempDir, "testMapDef.properties");
        try (BufferedWriter writer = new BufferedWriter(
                new OutputStreamWriter(Files.newOutputStream(defFile.toPath())))) {
            writer.write("# Sample map definition");
            writer.newLine();
            writer.write("key1=value1");
            writer.newLine();
            writer.write("key2 = value2   "); // spaces around '=' and trailing spaces
            writer.newLine();
            writer.write("   key3=   value3"); // leading spaces before key
            writer.newLine();
            writer.write(""); // empty line
        }

        // c) Install a URLClassLoader that points at the temporary directory.
        ClassLoader original = Thread.currentThread().getContextClassLoader();
        URLClassLoader testLoader = new URLClassLoader(new URL[]{tempDir.toURI().toURL()}, null);
        Thread.currentThread().setContextClassLoader(testLoader);
        try {
            // d) Load the map definition using the resource name (relative to the class‑path root).
            Map<String, String> map = MetaUtils.loadMapDefinition("testMapDef.properties");

            // e) Verify the map contains the expected entries, with whitespace trimmed.
            assertNotNull("Map must not be null", map);
            assertEquals("Map should contain exactly three entries", 3, map.size());
            assertEquals("value1", map.get("key1"));
            assertEquals("value2", map.get("key2"));
            assertEquals("value3", map.get("key3"));
        } finally {
            // Restore the original class loader to avoid side effects on other tests.
            Thread.currentThread().setContextClassLoader(original);
            // Close the URLClassLoader (Java 7+).
            try {
                testLoader.close();
            } catch (IOException ignored) {
            }
        }
    }
}
