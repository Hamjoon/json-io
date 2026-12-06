package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.util.Map;
import java.util.Set;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_loadClassToSetOfStrings_48_SDTest {

    // a dummy class used in the test file
    public static class DummyClass {}

    @Test
    public void testLoadClassToSetOfStrings() throws Exception {
        // ------------------------------------------------------------
        // 1. Create a temporary file that mimics the expected format.
        // ------------------------------------------------------------
        File temp = File.createTempFile("classToSet", ".txt");
        temp.deleteOnExit();

        try (BufferedWriter bw = new BufferedWriter(new FileWriter(temp))) {
            // valid entry for a known JDK class
            bw.write("java.lang.String=alpha,beta,gamma");
            bw.newLine();
            // valid entry for the dummy class defined above
            bw.write(ReadOptionsBuilder_loadClassToSetOfStrings_48_SDTest.DummyClass.getName()
                     + "=field1,field2");
            bw.newLine();
            // an entry that refers to a non‑existent class – should be ignored
            bw.write("com.nonexistent.Foo=ignored");
            bw.newLine();
            // a comment line – should be ignored
            bw.write("# this is a comment");
            bw.newLine();
            // an empty line – should be ignored
            bw.newLine();
        }

        // ------------------------------------------------------------
        // 2. Invoke the method under test.
        // ------------------------------------------------------------
        Map<Class<?>, Set<String>> result = ReadOptionsBuilder.loadClassToSetOfStrings(temp.getAbsolutePath());

        // ------------------------------------------------------------
        // 3. Verify the map contains the expected entries.
        // ------------------------------------------------------------
        assertNotNull("Result map must not be null", result);
        assertEquals("Map should contain exactly two entries", 2, result.size());

        // Verify java.lang.String entry
        Set<String> stringSet = result.get(String.class);
        assertNotNull("String.class entry must be present", stringSet);
        assertEquals("String entry should contain three values", 3, stringSet.size());
        assertTrue(stringSet.contains("alpha"));
        assertTrue(stringSet.contains("beta"));
        assertTrue(stringSet.contains("gamma"));

        // Verify DummyClass entry
        Set<String> dummySet = result.get(DummyClass.class);
        assertNotNull("DummyClass entry must be present", dummySet);
        assertEquals("DummyClass entry should contain two values", 2, dummySet.size());
        assertTrue(dummySet.contains("field1"));
        assertTrue(dummySet.contains("field2"));

        // Ensure the non‑existent class was ignored
        assertFalse("Map must not contain an entry for the unknown class",
                result.keySet().stream().anyMatch(c -> c.getName().equals("com.nonexistent.Foo")));
    }
}
