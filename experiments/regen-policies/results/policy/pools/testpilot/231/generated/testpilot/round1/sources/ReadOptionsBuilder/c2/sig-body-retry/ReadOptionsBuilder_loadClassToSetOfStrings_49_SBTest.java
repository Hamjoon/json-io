package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.net.URL;
import java.util.Map;
import java.util.Set;

import static org.junit.Assert.*;

/**
 * Tests for {@link ReadOptionsBuilder#loadClassToSetOfStrings(String)}.
 */
public class ReadOptionsBuilder_loadClassToSetOfStrings_49_SBTest {

    @Test
    public void testLoadClassToSetOfStrings() throws IOException {
        // Determine a location that is on the runtime classpath (the root of the test classes)
        URL classpathRootUrl = this.getClass().getClassLoader().getResource("");
        assertNotNull("Classpath root should be resolvable", classpathRootUrl);
        File classpathRoot = new File(classpathRootUrl.getPath());

        // Create a temporary properties file inside the classpath root
        String resourceName = "tempClassMap.properties";
        File tempFile = new File(classpathRoot, resourceName);
        tempFile.deleteOnExit();

        // Write a few entries: two valid classes and one invalid class name
        try (FileWriter writer = new FileWriter(tempFile)) {
            writer.write("java.lang.String=alpha,beta,gamma\n");
            writer.write("java.util.List=one,two\n");
            writer.write("non.existent.Class=ignored\n");
        }

        // Invoke the method under test using the resource name (not an absolute path)
        Map<Class<?>, Set<String>> result = ReadOptionsBuilder.loadClassToSetOfStrings(resourceName);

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

        // Ensure the bogus class name was ignored (no entry for it)
        assertFalse("Result should not contain an entry for the bogus class",
                result.keySet().stream().anyMatch(cls -> "non.existent.Class".equals(cls.getName())));
    }
}
