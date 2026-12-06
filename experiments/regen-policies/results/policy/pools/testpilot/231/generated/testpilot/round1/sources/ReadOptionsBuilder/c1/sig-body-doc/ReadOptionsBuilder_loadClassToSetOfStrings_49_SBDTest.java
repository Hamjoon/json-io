package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.util.Map;
import java.util.Set;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_loadClassToSetOfStrings_49_SBDTest {

    @Test
    public void testLoadClassToSetOfStrings() throws IOException {
        // ------------------------------------------------------------
        // Prepare a temporary properties file that will be visible on the
        // test‑class classpath.  The test classes are loaded from the
        // directory returned by the context class loader's "" resource.
        // ------------------------------------------------------------
        String fileName = "tempClassMap.properties";
        File tempFile = new File(
                Thread.currentThread().getContextClassLoader().getResource("").getPath(),
                fileName);

        // Ensure the file does not already exist (in case a previous run failed)
        if (tempFile.exists()) {
            assertTrue("Could not delete pre‑existing temp file", tempFile.delete());
        }

        // Write a simple map definition:
        //   java.lang.String=alpha,beta
        //   java.lang.Integer=one,two,three
        //   non.existent.Class=ignored
        try (FileWriter writer = new FileWriter(tempFile)) {
            writer.write("java.lang.String=alpha,beta\n");
            writer.write("java.lang.Integer=one,two,three\n");
            writer.write("non.existent.Class=ignored\n");
        }

        try {
            // ------------------------------------------------------------
            // Invoke the package‑private static method directly (the test class
            // resides in the same package, so it has access).
            // ------------------------------------------------------------
            Map<Class<?>, Set<String>> result = ReadOptionsBuilder.loadClassToSetOfStrings(fileName);

            // ------------------------------------------------------------
            // Verify that the map contains the expected classes.
            // ------------------------------------------------------------
            assertNotNull("Result map should not be null", result);
            assertEquals("Map should contain exactly 2 entries (invalid class ignored)",
                    2, result.size());

            // Verify entry for java.lang.String
            Set<String> stringSet = result.get(String.class);
            assertNotNull("String entry should be present", stringSet);
            assertEquals("String set should contain 2 elements", 2, stringSet.size());
            assertTrue(stringSet.contains("alpha"));
            assertTrue(stringSet.contains("beta"));

            // Verify entry for java.lang.Integer
            Set<String> intSet = result.get(Integer.class);
            assertNotNull("Integer entry should be present", intSet);
            assertEquals("Integer set should contain 3 elements", 3, intSet.size());
            assertTrue(intSet.contains("one"));
            assertTrue(intSet.contains("two"));
            assertTrue(intSet.contains("three"));

            // Ensure the non‑existent class was ignored
            assertFalse("Map should not contain the bogus class",
                    result.keySet().stream().anyMatch(c -> "non.existent.Class".equals(c.getName())));
        } finally {
            // Clean up the temporary file regardless of test outcome
            if (tempFile.exists()) {
                assertTrue("Could not delete temporary file", tempFile.delete());
            }
        }
    }
}
