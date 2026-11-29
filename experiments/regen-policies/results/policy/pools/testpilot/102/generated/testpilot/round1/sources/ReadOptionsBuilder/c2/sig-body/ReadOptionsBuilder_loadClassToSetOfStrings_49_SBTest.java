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

    @Test
    public void testLoadClassToSetOfStrings() throws IOException {
        // -----------------------------------------------------------------
        // 1) Create a temporary definition file that the method will read.
        // -----------------------------------------------------------------
        File temp = File.createTempFile("classToSet", ".txt");
        temp.deleteOnExit();

        try (FileWriter writer = new FileWriter(temp)) {
            // valid class entries
            writer.write("java.lang.String=alpha,beta\n");
            writer.write("java.util.List=one,two,three\n");
            // an entry with a class that does not exist – should be ignored
            writer.write("non.existent.Foo=ignored\n");
        }

        // -----------------------------------------------------------------
        // 2) Invoke the method under test.
        // -----------------------------------------------------------------
        Map<Class<?>, Set<String>> result = ReadOptionsBuilder.loadClassToSetOfStrings(temp.getAbsolutePath());

        // -----------------------------------------------------------------
        // 3) Verify the map contains the expected entries.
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
