package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.net.URL;
import java.nio.file.Paths;
import java.util.Map;
import java.util.Set;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_loadClassToSetOfStrings_48_SDTest {

    @Test
    public void testLoadClassToSetOfStrings() throws IOException {
        // ----- arrange -------------------------------------------------------
        // Determine the root of the test‑class classpath (e.g. target/test-classes)
        URL classpathRootUrl = getClass().getClassLoader().getResource("");
        assertNotNull("Could not locate classpath root", classpathRootUrl);
        File classpathRoot = Paths.get(classpathRootUrl.getPath()).toFile();

        // Create a temporary file *inside* the classpath so that the method can find it as a resource
        File resourceFile = new File(classpathRoot, "classToSet.txt");
        // Ensure the file is removed after the test runs
        resourceFile.deleteOnExit();

        try (FileWriter writer = new FileWriter(resourceFile)) {
            // valid entries
            writer.write("java.lang.String=alpha,beta\n");
            writer.write("java.util.ArrayList=gamma,delta\n");
            // an entry that refers to a non‑existent class – should be ignored
            writer.write("non.existent.Foo=ignored\n");
            // a comment line and a blank line – also ignored
            writer.write("# this is a comment\n");
            writer.write("\n");
        }

        // ----- act -----------------------------------------------------------
        // The method expects a *resource* name, not an absolute file system path
        Map<Class<?>, Set<String>> result =
                ReadOptionsBuilder.loadClassToSetOfStrings("classToSet.txt");

        // ----- assert ---------------------------------------------------------
        assertNotNull("Result map must not be null", result);
        // only the two real classes should be present
        assertEquals("Map should contain exactly two entries", 2, result.size());

        // verify java.lang.String mapping
        Set<String> stringSet = result.get(String.class);
        assertNotNull("String class entry must exist", stringSet);
        assertTrue("String set must contain 'alpha'", stringSet.contains("alpha"));
        assertTrue("String set must contain 'beta'", stringSet.contains("beta"));
        assertEquals("String set should contain exactly two values", 2, stringSet.size());

        // verify java.util.ArrayList mapping
        Set<String> listSet = result.get(java.util.ArrayList.class);
        assertNotNull("ArrayList class entry must exist", listSet);
        assertTrue("ArrayList set must contain 'gamma'", listSet.contains("gamma"));
        assertTrue("ArrayList set must contain 'delta'", listSet.contains("delta"));
        assertEquals("ArrayList set should contain exactly two values", 2, listSet.size());

        // ensure the non‑existent class was ignored
        assertFalse("Map must not contain the bogus class",
                result.keySet().stream().anyMatch(c -> c.getName().equals("non.existent.Foo")));
    }
}
