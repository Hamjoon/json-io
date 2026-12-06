package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.util.Map;
import java.util.Set;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_loadClassToSetOfStrings_48_SBTest {

    @Test
    public void testLoadClassToSetOfStrings() throws IOException {
        // Determine the root of the test‑class classpath (e.g. target/test-classes)
        String classpathRoot = getClass().getClassLoader().getResource("").getPath();

        // Create a temporary properties‑style file **inside** the classpath so that
        // ReadOptionsBuilder can locate it via getResourceAsStream().
        String resourceName = "tempReadOptions.properties";
        File temp = new File(classpathRoot, resourceName);
        temp.deleteOnExit();

        try (FileWriter writer = new FileWriter(temp)) {
            // valid class entries
            writer.write("java.lang.String=alpha,beta\n");
            writer.write("java.util.List=first,second,third\n");
            // an entry with a non‑existent class – should be ignored
            writer.write("com.fake.DoesNotExist=ignore\n");
        }

        // Invoke the method under test using the *resource* name (not an absolute path)
        Map<Class<?>, Set<String>> result = ReadOptionsBuilder.loadClassToSetOfStrings(resourceName);

        // Verify that the map contains the two real classes only
        assertEquals("Map should contain exactly two entries", 2, result.size());

        // Verify entry for java.lang.String
        Set<String> stringSet = result.get(String.class);
        assertNotNull("String class entry should be present", stringSet);
        assertEquals("String set should contain two elements", 2, stringSet.size());
        assertTrue(stringSet.contains("alpha"));
        assertTrue(stringSet.contains("beta"));

        // Verify entry for java.util.List
        Set<String> listSet = result.get(java.util.List.class);
        assertNotNull("List class entry should be present", listSet);
        assertEquals("List set should contain three elements", 3, listSet.size());
        assertTrue(listSet.contains("first"));
        assertTrue(listSet.contains("second"));
        assertTrue(listSet.contains("third"));

        // Verify that the non‑existent class was ignored (no null key should be present)
        assertFalse("Non‑existent class should not be present", result.containsKey(null));
    }
}
