package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;

import java.io.File;
import java.io.PrintWriter;
import java.util.Map;
import java.util.Set;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_loadClassToSetOfStrings_49_SDTest {

    @Test
    public void testLoadClassToSetOfStrings() throws Exception {
        // Create a temporary file that mimics the expected format:
        //   fully.qualified.ClassName=field1,field2,...
        // Blank lines and comment lines (starting with '#') should be ignored.
        File temp = File.createTempFile("readoptions", ".txt");
        temp.deleteOnExit();

        try (PrintWriter out = new PrintWriter(temp)) {
            out.println("# This is a comment and should be ignored");
            out.println("");
            out.println("java.lang.String=foo,bar");
            out.println("java.util.List=baz");
            out.println("non.existent.Class=ignored"); // should be silently ignored
        }

        // Invoke the method under test
        Map<Class<?>, Set<String>> result = ReadOptionsBuilder.loadClassToSetOfStrings(temp.getAbsolutePath());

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
        }
    }
}
