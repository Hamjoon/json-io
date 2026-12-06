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
        // -----------------------------------------------------------------
        // 1. Create a temporary directory that will act as a class‑path root
        // -----------------------------------------------------------------
        Path tempDir = Files.createTempDirectory("metautils-test-");
        tempDir.toFile().deleteOnExit();

        // --------------------------------------------------------------
        // 2. Write a properties‑style file that contains comments, blanks,
        //    and key/value pairs with various whitespace patterns.
        // --------------------------------------------------------------
        Path propFile = tempDir.resolve("testMap.properties");
        try (PrintWriter out = new PrintWriter(Files.newBufferedWriter(propFile))) {
            out.println("# This is a comment and must be ignored");
            out.println();
            out.println("  key1 = value1   ");
            out.println("key2=value2");
            out.println("   key3    =    value with spaces   ");
            out.println();
            out.println("# Another comment");
        }
        propFile.toFile().deleteOnExit();

        // --------------------------------------------------------------
        // 3. Install a URLClassLoader that points at the temporary directory
        //    and make it the current thread's context class loader.
        // --------------------------------------------------------------
        URL[] urls = new URL[]{tempDir.toUri().toURL()};
        ClassLoader originalCl = Thread.currentThread().getContextClassLoader();
        URLClassLoader testCl = new URLClassLoader(urls, originalCl);
        Thread.currentThread().setContextClassLoader(testCl);

        try {
            // --------------------------------------------------------------
            // 4. Invoke the method under test.
            // --------------------------------------------------------------
            Map<String, String> result = MetaUtils.loadMapDefinition("testMap.properties");

            // --------------------------------------------------------------
            // 5. Verify that the map contains exactly the expected entries.
            // --------------------------------------------------------------
            assertNotNull("Resulting map must not be null", result);
            assertEquals("Map should contain three entries", 3, result.size());

            assertEquals("value1", result.get("key1"));
            assertEquals("value2", result.get("key2"));
            assertEquals("value with spaces", result.get("key3"));

            // Ensure that no comment or blank line produced a key.
            assertFalse("Map must not contain a key for a comment line", result.containsKey("# This is a comment and must be ignored"));
        } finally {
            // --------------------------------------------------------------
            // 6. Restore the original class loader to avoid side effects.
            // --------------------------------------------------------------
            Thread.currentThread().setContextClassLoader(originalCl);
            testCl.close();
        }
    }
}
