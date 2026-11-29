package com.cedarsoftware.io;

import com.cedarsoftware.io.MetaUtils;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;
import java.nio.file.Files;
import java.nio.file.Path;
import java.net.URL;
import java.net.URLClassLoader;

/**
 * Tests for {@link MetaUtils#loadMapDefinition(String)}.
 */
public class MetaUtils_loadMapDefinition_5_SDTest {

    @Test
    public void testLoadMapDefinition() throws Exception {
        // ----- arrange -------------------------------------------------------
        // Create a temporary directory that will act as a class‑path root.
        Path tempDir = Files.createTempDirectory("metautils-test-");
        // Ensure the temporary directory is deleted on JVM exit.
        tempDir.toFile().deleteOnExit();

        // Write a properties‑style file that contains comments, blank lines,
        // and various whitespace patterns.
        String fileName = "testMap.properties";
        Path propFile = tempDir.resolve(fileName);
        String content = ""
                + "# This is a comment line and must be ignored\n"
                + "key1 = value1\n"
                + "key2=value2\n"
                + "\n"                     // blank line – ignored
                + "   key3   =   value with spaces   \n"
                + "# Another comment\n";
        Files.write(propFile, content.getBytes());
        propFile.toFile().deleteOnExit();

        // Install a URLClassLoader that points to the temporary directory.
        ClassLoader original = Thread.currentThread().getContextClassLoader();
        URLClassLoader testLoader = new URLClassLoader(new URL[]{tempDir.toUri().toURL()}, original);
        Thread.currentThread().setContextClassLoader(testLoader);

        try {
            // ----- act ---------------------------------------------------------
            Map<String, String> result = MetaUtils.loadMapDefinition(fileName);

            // ----- assert ------------------------------------------------------
            assertNotNull("Result map must not be null", result);
            assertEquals("Map should contain exactly three entries", 3, result.size());

            assertEquals("value1", result.get("key1"));
            assertEquals("value2", result.get("key2"));
            assertEquals("value with spaces", result.get("key3"));
        } finally {
            // ----- cleanup ------------------------------------------------------
            Thread.currentThread().setContextClassLoader(original);
            // (The temporary files are scheduled for deletion on exit.)
        }
    }
}
