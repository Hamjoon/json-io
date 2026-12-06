package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.io.File;
import java.io.FileWriter;
import java.io.PrintWriter;
import java.net.URI;
import java.util.Map;
import java.util.Set;

/**
 * Tests for {@link ReadOptionsBuilder#loadClassToSetOfStrings(String)}.
 *
 * The {@code loadClassToSetOfStrings} method expects the file name to be a *resource* that can be
 * located via the context class loader (i.e. it must be on the class‑path).  The original test
 * passed an absolute file system path which caused an {@code IllegalArgumentException}.
 *
 * This fixed version writes the temporary file into the root of the test‑class output directory
 * (which is on the class‑path) and then loads it by its simple name.
 */
public class ReadOptionsBuilder_loadClassToSetOfStrings_49_STest {

    @Test
    public void testLoadClassToSetOfStrings() throws Exception {
        // Determine the directory that is on the class‑path (target/test-classes or similar)
        URI classPathRootUri = getClass().getClassLoader().getResource("").toURI();
        File classPathRoot = new File(classPathRootUri);
        assertTrue("Class‑path root must be a directory", classPathRoot.isDirectory());

        // Create a temporary file *inside* that directory so it can be found as a resource
        File temp = File.createTempFile("classMap", ".txt", classPathRoot);
        // Ensure the file will be removed after the test finishes
        temp.deleteOnExit();

        // Populate the file with the expected format
        try (PrintWriter pw = new PrintWriter(new FileWriter(temp))) {
            pw.println("java.lang.String=toString, hashCode");
            pw.println("java.util.ArrayList=add,remove");
            pw.println();                     // blank line should be ignored
            pw.println("# comment line");    // comment line should be ignored
        }

        // Load using only the file name (resource name), not the absolute path
        String resourceName = temp.getName(); // e.g. classMap1234567890.txt
        Map<Class<?>, Set<String>> result = ReadOptionsBuilder.loadClassToSetOfStrings(resourceName);

        // Verify the map is populated correctly
        assertNotNull("Result map must not be null", result);
        assertEquals("Map should contain exactly two entries", 2, result.size());

        // Verify entries for java.lang.String
        Set<String> stringSet = result.get(String.class);
        assertNotNull("String class entry must exist", stringSet);
        assertThat("String entry values", stringSet,
                Matchers.containsInAnyOrder("toString", "hashCode"));

        // Verify entries for java.util.ArrayList
        Set<String> listSet = result.get(java.util.ArrayList.class);
        assertNotNull("ArrayList class entry must exist", listSet);
        assertThat("ArrayList entry values", listSet,
                Matchers.containsInAnyOrder("add", "remove"));
    }
}
