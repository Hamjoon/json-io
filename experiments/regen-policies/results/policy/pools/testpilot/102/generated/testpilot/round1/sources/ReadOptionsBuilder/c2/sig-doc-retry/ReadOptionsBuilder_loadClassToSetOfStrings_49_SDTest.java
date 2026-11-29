package com.cedarsoftware.io;

import org.junit.Test;

import java.io.File;
import java.io.PrintWriter;
import java.net.URI;
import java.util.Map;
import java.util.Set;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_loadClassToSetOfStrings_49_SDTest {

    @Test
    public void testLoadClassToSetOfStrings() throws Exception {
        /*
         * The method under test expects a *resource* path that can be located via the
         * context class loader (i.e. a file that lives somewhere on the test class‑path).
         * We therefore create the temporary file inside the same package directory that
         * the compiled test classes are placed (target/test-classes/com/cedarsoftware/io/).
         * This location is on the class‑path, so the file can be loaded by name.
         */

        // Determine the directory that corresponds to this package on the class‑path
        URI packageUri = ReadOptionsBuilder_loadClassToSetOfStrings_49_SDTest.class
                .getResource("")
                .toURI();
        File packageDir = new File(packageUri);
        assertTrue("Package directory must exist and be a directory", packageDir.isDirectory());

        // Create the temporary resource file inside that directory
        File resourceFile = new File(packageDir, "tempReadOptions.txt");
        resourceFile.deleteOnExit();

        try (PrintWriter out = new PrintWriter(resourceFile)) {
            out.println("# This is a comment and should be ignored");
            out.println("");
            out.println("java.lang.String=foo,bar");
            out.println("java.util.List=baz");
            out.println("non.existent.Class=ignored"); // should be silently ignored
        }

        // Build the resource path relative to the class‑path root
        String resourcePath = "com/cedarsoftware/io/" + resourceFile.getName();

        // Invoke the method under test
        Map<Class<?>, Set<String>> result = ReadOptionsBuilder.loadClassToSetOfStrings(resourcePath);

        // Verify that the map contains the expected entries
        assertNotNull("Result map must not be null", result);
        assertEquals("Map should contain exactly two valid class entries", 2, result.size());

        // Verify entry for java.lang.String
        Set<String> stringFields = result.get(String.class);
        assertNotNull("String class entry must be present", stringFields);
        assertEquals("String entry should contain two fields", 2, stringFields.size());
        assertTrue("String entry should contain 'foo'", stringFields.contains("foo"));
        assertTrue("String entry should contain 'bar'", stringFields.contains("bar"));

        // Verify entry for java.util.List
        Set<String> listFields = result.get(java.util.List.class);
        assertNotNull("List class entry must be present", listFields);
        assertEquals("List entry should contain one field", 1, listFields.size());
        assertTrue("List entry should contain 'baz'", listFields.contains("baz"));

        // Ensure that the non‑existent class was ignored and not present in the map
        try {
            Class<?> bogus = Class.forName("non.existent.Class");
            assertNull("Bogus class should not be a key in the map", result.get(bogus));
        } catch (ClassNotFoundException ignored) {
            // Expected – the class does not exist, confirming it was ignored.
        } finally {
            // Clean up the temporary resource file
            if (resourceFile.exists()) {
                //noinspection ResultOfMethodCallIgnored
                resourceFile.delete();
            }
        }
    }
}
