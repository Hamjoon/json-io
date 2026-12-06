package com.cedarsoftware.io;

import com.cedarsoftware.io.MetaUtils;
import org.junit.Test;

import java.io.IOException;
import java.io.PrintWriter;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Set;

import static org.junit.Assert.*;

public class MetaUtils_loadSetDefinition_6_SDTest {

    @Test
    public void testLoadSetDefinition() throws IOException {
        // ----- Arrange -------------------------------------------------------
        // Create a temporary directory that will act as a custom class‑path root
        Path tempDir = Files.createTempDirectory("metautils-test-");
        Path resourceFile = tempDir.resolve("testSet.txt");

        // Write a resource file containing comments, blank lines and values
        try (PrintWriter pw = new PrintWriter(Files.newBufferedWriter(resourceFile))) {
            pw.println("# This is a comment line and must be ignored");
            pw.println("value1");
            pw.println("");                     // blank line – ignore
            pw.println("value2");
            pw.println("   # another comment with leading spaces");
            pw.println("value3");
        }

        // Build a URLClassLoader that points to the temporary directory
        URL[] urls = new URL[]{tempDir.toUri().toURL()};
        ClassLoader originalCl = Thread.currentThread().getContextClassLoader();
        URLClassLoader testCl = new URLClassLoader(urls, null); // no parent to avoid accidental hits

        try {
            // Switch the thread's context class loader so MetaUtils can find the file
            Thread.currentThread().setContextClassLoader(testCl);

            // ----- Act ---------------------------------------------------------
            Set<String> result = MetaUtils.loadSetDefinition("testSet.txt");

            // ----- Assert ------------------------------------------------------
            assertNotNull("Resulting set must not be null", result);
            assertEquals("Resulting set must contain exactly three entries", 3, result.size());
            assertTrue("Set must contain 'value1'", result.contains("value1"));
            assertTrue("Set must contain 'value2'", result.contains("value2"));
            assertTrue("Set must contain 'value3'", result.contains("value3"));
        } finally {
            // ----- Cleanup ------------------------------------------------------
            Thread.currentThread().setContextClassLoader(originalCl);
            // Delete temporary files (best‑effort; ignore failures)
            try {
                Files.deleteIfExists(resourceFile);
                Files.deleteIfExists(tempDir);
            } catch (IOException ignored) {
            }
        }
    }
}
