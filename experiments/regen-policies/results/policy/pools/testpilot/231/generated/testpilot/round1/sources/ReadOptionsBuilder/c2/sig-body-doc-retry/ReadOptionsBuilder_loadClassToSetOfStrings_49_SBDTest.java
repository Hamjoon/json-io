package com.cedarsoftware.io;

import org.junit.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import java.util.Set;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_loadClassToSetOfStrings_49_SBDTest {

    @Test
    public void testLoadClassToSetOfStrings() throws IOException {
        // Create a temporary definition file that mimics the format expected by
        // ReadOptionsBuilder.loadClassToSetOfStrings (className=commaSeparatedValues).
        Path tempFile = Files.createTempFile("readOptions", ".txt");
        try {
            // Write the definitions – one per line.
            StringBuilder sb = new StringBuilder();
            sb.append("java.lang.String=alpha,beta,gamma").append(System.lineSeparator());
            sb.append("java.util.List=first,second").append(System.lineSeparator());
            // Include a non‑existent class name; it should be ignored by the method.
            sb.append("non.existent.Class=ignore,me").append(System.lineSeparator());
            Files.writeString(tempFile, sb.toString());

            // Call the method under test.
            Map<Class<?>, Set<String>> result = ReadOptionsBuilder.loadClassToSetOfStrings(tempFile.toString());

            // Verify that the map contains the expected classes only.
            assertEquals("Result map should contain exactly two valid classes", 2, result.size());

            // Verify entries for java.lang.String
            Class<?> stringClass = Class.forName("java.lang.String");
            assertTrue("Result should contain java.lang.String key", result.containsKey(stringClass));
            Set<String> stringSet = result.get(stringClass);
            assertEquals("java.lang.String set size", 3, stringSet.size());
            assertTrue(stringSet.contains("alpha"));
            assertTrue(stringSet.contains("beta"));
            assertTrue(stringSet.contains("gamma"));

            // Verify entries for java.util.List
            Class<?> listClass = Class.forName("java.util.List");
            assertTrue("Result should contain java.util.List key", result.containsKey(listClass));
            Set<String> listSet = result.get(listClass);
            assertEquals("java.util.List set size", 2, listSet.size());
            assertTrue(listSet.contains("first"));
            assertTrue(listSet.contains("second"));

            // Verify that the non‑existent class was ignored.
            try {
                Class<?> bogus = Class.forName("non.existent.Class");
                // If the class somehow exists, ensure it is not in the result.
                assertFalse("Result must not contain non‑existent class", result.containsKey(bogus));
            } catch (ClassNotFoundException ignored) {
                // Expected – the class does not exist, so nothing to assert.
            }
        } finally {
            // Clean up the temporary file.
            Files.deleteIfExists(tempFile);
        }
    }
}
