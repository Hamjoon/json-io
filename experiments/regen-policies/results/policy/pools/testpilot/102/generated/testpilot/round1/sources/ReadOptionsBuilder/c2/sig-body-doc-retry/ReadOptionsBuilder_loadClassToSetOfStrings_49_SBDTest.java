package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.net.URL;
import java.net.URLClassLoader;
import java.util.Map;
import java.util.Set;

/**
 * Tests for {@link ReadOptionsBuilder#loadClassToSetOfStrings(String)}.
 *
 * The original test passed an absolute file system path to {@code loadClassToSetOfStrings},
 * but the method expects a *resource* name that can be located via the class‑loader.
 * This fixed version creates a temporary directory, writes the test file there,
 * installs a {@link URLClassLoader} that points at that directory as the thread's
 * context class‑loader, and then calls the method with just the file name.
 */
public class ReadOptionsBuilder_loadClassToSetOfStrings_49_SBDTest {

    @Test
    public void testLoadClassToSetOfStrings() throws IOException {
        // --------------------------------------------------------------------
        // 1️⃣  Create a temporary directory that will act as a class‑path root.
        // --------------------------------------------------------------------
        File tempDir = new File(System.getProperty("java.io.tmpdir"),
                "ReadOptionsBuilderTestResources_" + System.nanoTime());
        assertTrue("Failed to create temporary directory", tempDir.mkdirs());
        tempDir.deleteOnExit();

        // --------------------------------------------------------------------
        // 2️⃣  Write the resource file inside that directory.
        // --------------------------------------------------------------------
        File resourceFile = new File(tempDir, "classMap.txt");
        resourceFile.deleteOnExit();

        try (FileWriter writer = new FileWriter(resourceFile)) {
            // An unknown class – should be ignored.
            writer.write("non.existent.Class=foo,bar\n");
            // The current test class – should be loaded and its values parsed.
            writer.write(
                    "com.cedarsoftware.io.ReadOptionsBuilder_loadClassToSetOfStrings_49_SBDTest=alpha,beta\n");
        }

        // --------------------------------------------------------------------
        // 3️⃣  Install a URLClassLoader that knows about the temporary directory.
        // --------------------------------------------------------------------
        ClassLoader original = Thread.currentThread().getContextClassLoader();
        URLClassLoader urlClassLoader = new URLClassLoader(
                new URL[]{tempDir.toURI().toURL()}, original);
        Thread.currentThread().setContextClassLoader(urlClassLoader);

        try {
            // ----------------------------------------------------------------
            // 4️⃣  Invoke the method under test using only the *resource name*.
            // ----------------------------------------------------------------
            Map<Class<?>, Set<String>> result =
                    ReadOptionsBuilder.loadClassToSetOfStrings(resourceFile.getName());

            // ----------------------------------------------------------------
            // 5️⃣  Verify that the unknown class entry was skipped.
            // ----------------------------------------------------------------
            assertThat("Result must not contain a null key",
                    result.keySet(), Matchers.not(Matchers.hasItem((Class<?>) null)));

            // ----------------------------------------------------------------
            // 6️⃣  Verify that the map contains exactly one entry for this test class.
            // ----------------------------------------------------------------
            assertEquals("Exactly one entry should be present", 1, result.size());

            // ----------------------------------------------------------------
            // 7️⃣  Retrieve and validate the values for the test class.
            // ----------------------------------------------------------------
            Set<String> values = result.get(ReadOptionsBuilder_loadClassToSetOfStrings_49_SBDTest.class);
            assertNotNull("Expected entry for the test class", values);
            assertThat("Values should be split correctly",
                    values, Matchers.containsInAnyOrder("alpha", "beta"));
        } finally {
            // ----------------------------------------------------------------
            // 8️⃣  Restore the original context class‑loader to avoid side effects.
            // ----------------------------------------------------------------
            Thread.currentThread().setContextClassLoader(original);
        }
    }
}
