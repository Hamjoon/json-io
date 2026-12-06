package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.util.Map;
import java.util.Set;

/**
 * Tests for {@link ReadOptionsBuilder#loadClassToSetOfStrings(String)}.
 */
public class ReadOptionsBuilder_loadClassToSetOfStrings_49_SBTest {

    @Test
    public void testLoadClassToSetOfStrings() throws IOException {
        // Create a temporary definition file
        File tempFile = File.createTempFile("classMap", ".properties");
        tempFile.deleteOnExit();

        // Write a few entries: two valid classes and one invalid class name
        try (FileWriter writer = new FileWriter(tempFile)) {
            writer.write("java.lang.String=alpha,beta,gamma\n");
            writer.write("java.util.List=one,two\n");
            writer.write("non.existent.Class=ignored\n");
        }

        // Invoke the method under test
        Map<Class<?>, Set<String>> result = ReadOptionsBuilder.loadClassToSetOfStrings(tempFile.getAbsolutePath());

        // Verify that the map contains exactly the two valid classes
        assertEquals("Map should contain two entries (String and List)", 2, result.size());

        // Verify the entry for java.lang.String
        Set<String> stringSet = result.get(String.class);
        assertNotNull("String.class entry should be present", stringSet);
        assertEquals("String entry should contain three values", 3, stringSet.size());
        assertTrue(stringSet.contains("alpha"));
        assertTrue(stringSet.contains("beta"));
        assertTrue(stringSet.contains("gamma"));

        // Verify the entry for java.util.List
        Set<String> listSet = result.get(java.util.List.class);
        assertNotNull("List.class entry should be present", listSet);
        assertEquals("List entry should contain two values", 2, listSet.size());
        assertTrue(listSet.contains("one"));
        assertTrue(listSet.contains("two"));

        // Ensure the bogus class name was ignored
        assertFalse("Result should not contain the bogus class", result.containsKey(null));
    }
}
