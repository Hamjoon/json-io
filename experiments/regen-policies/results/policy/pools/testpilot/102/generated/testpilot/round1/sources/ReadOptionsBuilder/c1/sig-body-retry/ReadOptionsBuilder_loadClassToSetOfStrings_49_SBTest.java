package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.io.File;
import java.io.IOException;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import java.util.Set;

/**
 * Tests for the {@code ReadOptionsBuilder.loadClassToSetOfStrings(String)} method.
 *
 * The original test used an absolute file system path, but {@code loadClassToSetOfStrings}
 * expects a *resource* name that can be found via the thread context {@link ClassLoader}.
 * This fixed version creates a temporary directory, writes the definition file there,
 * installs a {@link URLClassLoader} that points at that directory as the context
 * class loader, and then loads the resource by its simple name.
 */
public class ReadOptionsBuilder_loadClassToSetOfStrings_49_SBTest {

    @Test
    public void testLoadClassToSetOfStrings() throws IOException {
        // -----------------------------------------------------------------
        // 1) Create a temporary directory that will act as a fake "resources"
        //    folder and write the definition file into it.
        // -----------------------------------------------------------------
        Path tempDir = Files.createTempDirectory("readOptionsDefResources");
        File defFile = new File(tempDir.toFile(), "readOptionsDef.txt");
        try {
            String content = ""
                    + "java.lang.String=alpha,beta\n"
                    + "java.util.ArrayList=one,two,three\n"
                    + "non.existent.Class=ignored\n";
            Files.write(defFile.toPath(), content.getBytes());

            // -----------------------------------------------------------------
            // 2) Install a URLClassLoader that points at the temporary directory
            //    as the thread‑context class loader. The method under test will
            //    look for the resource using this loader.
            // -----------------------------------------------------------------
            URL[] urls = new URL[]{tempDir.toUri().toURL()};
            ClassLoader originalCl = Thread.currentThread().getContextClassLoader();
            URLClassLoader tempCl = new URLClassLoader(urls, originalCl);
            Thread.currentThread().setContextClassLoader(tempCl);

            try {
                // -----------------------------------------------------------------
                // 3) Invoke the method under test, passing only the resource name.
                // -----------------------------------------------------------------
                Map<Class<?>, Set<String>> result =
                        ReadOptionsBuilder.loadClassToSetOfStrings("readOptionsDef.txt");

                // -----------------------------------------------------------------
                // 4) Verify the result.
                // -----------------------------------------------------------------
                assertEquals("Result map should contain exactly two entries", 2, result.size());

                // Verify the Set for java.lang.String.
                Set<String> stringSet = result.get(String.class);
                assertNotNull("String class entry should be present", stringSet);
                assertThat(stringSet, Matchers.containsInAnyOrder("alpha", "beta"));

                // Verify the Set for java.util.ArrayList.
                Set<String> listSet = result.get(java.util.ArrayList.class);
                assertNotNull("ArrayList class entry should be present", listSet);
                assertThat(listSet, Matchers.containsInAnyOrder("one", "two", "three"));

                // Ensure the invalid class name was ignored.
                assertFalse("Result map must not contain the invalid class",
                        result.keySet().stream()
                                .anyMatch(c -> c.getName().equals("non.existent.Class")));
            } finally {
                // Restore the original context class loader no matter what.
                Thread.currentThread().setContextClassLoader(originalCl);
                // Close the temporary URLClassLoader (Java 7+).
                try {
                    tempCl.close();
                } catch (IOException ignored) {
                }
            }
        } finally {
            // -----------------------------------------------------------------
            // 5) Clean up the temporary files and directory.
            // -----------------------------------------------------------------
            Files.deleteIfExists(defFile.toPath());
            Files.deleteIfExists(tempDir);
        }
    }
}
