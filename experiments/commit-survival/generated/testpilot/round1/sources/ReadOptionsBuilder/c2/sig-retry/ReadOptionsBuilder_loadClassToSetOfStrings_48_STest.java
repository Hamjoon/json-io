package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;

import java.net.URL;
import java.net.URLClassLoader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import java.util.Set;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_loadClassToSetOfStrings_48_STest {

    @Test
    public void testLoadClassToSetOfStrings() throws Exception {
        // -----------------------------------------------------------------
        // 1) Create a temporary directory that will act as a custom class‑path
        //    location for the resource file.
        // -----------------------------------------------------------------
        Path tempDir = Files.createTempDirectory("readoptions_test");
        Path resourceFile = tempDir.resolve("testReadOptions.txt");

        // -----------------------------------------------------------------
        // 2) Write the expected content to the file.
        // -----------------------------------------------------------------
        String content = ""
                + "java.lang.String=alpha,beta,gamma\n"
                + "java.util.List=one,two\n";
        Files.writeString(resourceFile, content);

        // -----------------------------------------------------------------
        // 3) Install a temporary ClassLoader that includes the directory
        //    containing the resource file.  The method under test looks for
        //    the file via the context ClassLoader, so we replace it for the
        //    duration of the test.
        // -----------------------------------------------------------------
        ClassLoader original = Thread.currentThread().getContextClassLoader();
        URLClassLoader temporaryLoader = new URLClassLoader(
                new URL[]{tempDir.toUri().toURL()},
                original);
        Thread.currentThread().setContextClassLoader(temporaryLoader);

        try {
            // -----------------------------------------------------------------
            // 4) Invoke the package‑private static method.  Because the test
            //    class lives in the same package as ReadOptionsBuilder we can
            //    call it directly.
            // -----------------------------------------------------------------
            Map<Class<?>, Set<String>> result =
                    ReadOptionsBuilder.loadClassToSetOfStrings("testReadOptions.txt");

            // -----------------------------------------------------------------
            // 5) Verify the map contains the expected entries.
            // -----------------------------------------------------------------
            assertEquals("Map should contain two entries", 2, result.size());

            Set<String> stringSet = result.get(String.class);
            assertNotNull("Entry for java.lang.String should exist", stringSet);
            assertEquals("String set should contain three elements", 3, stringSet.size());
            assertTrue(stringSet.contains("alpha"));
            assertTrue(stringSet.contains("beta"));
            assertTrue(stringSet.contains("gamma"));

            Set<String> listSet = result.get(java.util.List.class);
            assertNotNull("Entry for java.util.List should exist", listSet);
            assertEquals("List set should contain two elements", 2, listSet.size());
            assertTrue(listSet.contains("one"));
            assertTrue(listSet.contains("two"));
        } finally {
            // -----------------------------------------------------------------
            // 6) Restore the original ClassLoader and clean up temporary files.
            // -----------------------------------------------------------------
            Thread.currentThread().setContextClassLoader(original);
            temporaryLoader.close();
            Files.deleteIfExists(resourceFile);
            Files.deleteIfExists(tempDir);
        }
    }
}
