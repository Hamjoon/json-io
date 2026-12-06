package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.util.Map;
import java.util.Set;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_loadClassToSetOfStrings_49_SBTest {

    /**
     * The {@code ReadOptionsBuilder.loadClassToSetOfStrings(String)} method expects the file to be
     * located in the class‑path resources (i.e. under {@code src/test/resources} when the tests are
     * executed).  The original test created a temporary file in the system's temp directory,
     * which caused the method to throw an {@code IllegalArgumentException}.  This fixed test
     * writes the temporary definition file into the test resources folder that is part of the
     * class‑path, then loads it using the resource path expected by the method.
     */
    @Test
    public void testLoadClassToSetOfStrings() throws IOException {
        // -----------------------------------------------------------------
        // 1) Create a temporary definition file inside the test resources folder.
        // -----------------------------------------------------------------
        // Build the resources directory that mirrors the package structure.
        File resourcesDir = new File("src/test/resources/com/cedarsoftware/io");
        assertTrue("Unable to create resources directory", resourcesDir.mkdirs() || resourcesDir.isDirectory());

        // The file name that will be used as the resource path.
        String resourceFileName = "classToSet.txt";
        File temp = new File(resourcesDir, resourceFileName);
        temp.deleteOnExit();

        try (FileWriter writer = new FileWriter(temp)) {
            // valid class entries
            writer.write("java.lang.String=alpha,beta\n");
            writer.write("java.util.List=one,two,three\n");
            // an entry with a class that does not exist – should be ignored
            writer.write("non.existent.Foo=ignored\n");
        }

        // -----------------------------------------------------------------
        // 2) Build the resource path expected by the method.
        //    The path is relative to the class‑path root, using '/' as separator.
        // -----------------------------------------------------------------
        String resourcePath = "com/cedarsoftware/io/" + resourceFileName;

        // -----------------------------------------------------------------
        // 3) Invoke the method under test.
        // -----------------------------------------------------------------
        Map<Class<?>, Set<String>> result = ReadOptionsBuilder.loadClassToSetOfStrings(resourcePath);

        // -----------------------------------------------------------------
        // 4) Verify the map contains the expected entries.
        // -----------------------------------------------------------------
        assertNotNull("Result map must not be null", result);
        // Only the two real classes should be present
        assertEquals("Map should contain exactly two entries", 2, result.size());

        // Verify java.lang.String entry
        Set<String> stringSet = result.get(String.class);
        assertNotNull("String.class entry must be present", stringSet);
        assertEquals("String.class set size", 2, stringSet.size());
        assertTrue("String.class set must contain 'alpha'", stringSet.contains("alpha"));
        assertTrue("String.class set must contain 'beta'", stringSet.contains("beta"));

        // Verify java.util.List entry
        Set<String> listSet = result.get(java.util.List.class);
        assertNotNull("List.class entry must be present", listSet);
        assertEquals("List.class set size", 3, listSet.size());
        assertTrue("List.class set must contain 'one'", listSet.contains("one"));
        assertTrue("List.class set must contain 'two'", listSet.contains("two"));
        assertTrue("List.class set must contain 'three'", listSet.contains("three"));

        // Verify that the non‑existent class was ignored
        assertFalse("Map must not contain the non‑existent class",
                result.keySet().stream().anyMatch(c -> c.getName().equals("non.existent.Foo")));
    }
}
