package com.cedarsoftware.io;

import org.junit.Test;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.net.URISyntaxException;
import java.util.Map;
import java.util.Set;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_loadClassToSetOfStrings_49_SDTest {

    @Test
    public void testLoadClassToSetOfStrings() throws IOException, URISyntaxException {
        /*
         * The implementation of ReadOptionsBuilder.loadClassToSetOfStrings(String) expects the
         * supplied file name to be located on the class‑path (i.e. in the resources folder).  The
         * original test passed an absolute temporary‑file path which caused the method to throw
         * an IllegalArgumentException.
         *
         * To make the test pass we create the temporary file **inside** the test‑resources
         * directory (the root of the class‑path for the test run).  The file is written, the
         * method under test is invoked with just the file name (no path), and finally the file
         * is deleted.
         */

        // Resolve the root of the test class‑path (target/test-classes or similar)
        File classPathRoot = new File(
                this.getClass().getClassLoader().getResource("").toURI()
        );

        // Create a temporary file inside that directory
        File temp = File.createTempFile("readoptions", ".txt", classPathRoot);
        // Ensure the file is removed after the test
        temp.deleteOnExit();

        // Write the expected content
        try (FileWriter writer = new FileWriter(temp)) {
            // a valid class name – java.lang.String
            writer.write("java.lang.String=alpha,beta,gamma\n");
            // an invalid class name – should be ignored by the loader
            writer.write("non.existent.Class=foo,bar\n");
        }

        // The method expects only the file name (relative to the class‑path)
        String fileName = temp.getName();

        // Invoke the method under test
        Map<Class<?>, Set<String>> result = ReadOptionsBuilder.loadClassToSetOfStrings(fileName);

        // Verify that the map contains exactly one entry for java.lang.String
        assertNotNull("Result map must not be null", result);
        assertEquals("Map should contain only one valid class entry", 1, result.size());

        // Verify the key is String.class
        assertTrue("Map should contain key java.lang.String", result.containsKey(String.class));

        // Verify the associated Set contains the expected values
        Set<String> values = result.get(String.class);
        assertNotNull("Value set for String.class must not be null", values);
        assertEquals("Value set should contain three elements", 3, values.size());
        assertTrue("Value set should contain 'alpha'", values.contains("alpha"));
        assertTrue("Value set should contain 'beta'", values.contains("beta"));
        assertTrue("Value set should contain 'gamma'", values.contains("gamma"));
    }
}
