package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.net.URISyntaxException;
import java.util.Map;
import java.util.Set;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_loadClassToSetOfStrings_48_STest {

    @Test
    public void testLoadClassToSetOfStrings() throws IOException, URISyntaxException {
        /*
         * The implementation of ReadOptionsBuilder.loadClassToSetOfStrings(String) reads the
         * supplied string as a *resource* name that must be available on the class‑path.
         * The original test tried to pass an absolute file system path, which caused the
         * method to look for a resource with that exact name and fail with a
         * JsonIoException.
         *
         * To keep the test self‑contained we create the temporary file **inside** the
         * directory that holds the compiled test classes (the class‑path root for the
         * test).  This directory is obtained from the protection domain of the test
         * class.  The file is then written with the expected format and the simple
         * file name (not the absolute path) is passed to the method under test.
         */

        // Determine the class‑path root that the test class is loaded from (e.g. target/test-classes)
        File classPathRoot = new File(
                ReadOptionsBuilder_loadClassToSetOfStrings_48_STest.class
                        .getProtectionDomain()
                        .getCodeSource()
                        .getLocation()
                        .toURI());

        // Create a temporary file *inside* that directory so it becomes a class‑path resource
        File temp = File.createTempFile("readoptions", ".txt", classPathRoot);
        temp.deleteOnExit(); // ensure cleanup even if the test fails

        // Write the test data – two valid entries, one invalid, a blank line and a comment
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

        // The method expects a *resource* name, i.e. the file name relative to the class‑path root
        String resourceName = temp.getName();

        // Invoke the method under test
        Map<Class<?>, Set<String>> result = ReadOptionsBuilder.loadClassToSetOfStrings(resourceName);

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
