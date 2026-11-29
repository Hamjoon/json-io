package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.util.Map;
import java.util.Set;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_loadClassToSetOfStrings_48_STest {

    @Test
    public void testLoadClassToSetOfStrings() throws IOException {
        // Create a temporary file that mimics the expected format:
        //   fully.qualified.ClassName=comma,separated,values
        // Include a valid class, an invalid class and some whitespace handling.
        File temp = File.createTempFile("readoptions", ".txt");
        temp.deleteOnExit();

        try (FileWriter writer = new FileWriter(temp)) {
            // valid entry – java.lang.String
            writer.write("java.lang.String=toString,hashCode,length\n");
            // entry with surrounding whitespace
            writer.write("   java.util.List   =add,remove ,clear   \n");
            // invalid class – should be ignored without throwing
            writer.write("com.nonexistent.Foo=bar,baz\n");
            // blank line and comment (starting with #) – should be ignored
            writer.write("\n");
            writer.write("# this is a comment line\n");
        }

        // Invoke the method under test
        Map<Class<?>, Set<String>> result = ReadOptionsBuilder.loadClassToSetOfStrings(temp.getAbsolutePath());

        // Verify that the map contains the two valid classes only
        assertNotNull("Result map must not be null", result);
        assertEquals("Map should contain exactly 2 entries", 2, result.size());

        // Verify java.lang.String entry
        Set<String> stringSet = result.get(String.class);
        assertNotNull("String class entry must be present", stringSet);
        assertEquals("String entry should contain 3 values", 3, stringSet.size());
        assertTrue(stringSet.contains("toString"));
        assertTrue(stringSet.contains("hashCode"));
        assertTrue(stringSet.contains("length"));

        // Verify java.util.List entry (class object is an interface)
        Set<String> listSet = result.get(java.util.List.class);
        assertNotNull("List class entry must be present", listSet);
        assertEquals("List entry should contain 3 values (ignoring whitespace)", 3, listSet.size());
        assertTrue(listSet.contains("add"));
        assertTrue(listSet.contains("remove"));
        assertTrue(listSet.contains("clear"));

        // Ensure the invalid class was not added
        assertFalse("Result must not contain the nonexistent class",
                result.keySet().stream().anyMatch(c -> c.getName().equals("com.nonexistent.Foo")));
    }
}
