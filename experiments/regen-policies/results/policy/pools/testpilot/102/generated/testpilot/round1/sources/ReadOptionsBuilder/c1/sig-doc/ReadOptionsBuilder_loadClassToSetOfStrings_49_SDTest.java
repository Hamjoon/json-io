package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.util.Map;
import java.util.Set;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_loadClassToSetOfStrings_49_SDTest {

    @Test
    public void testLoadClassToSetOfStrings() throws IOException {
        // Create a temporary file that mimics the expected format:
        //   fully.qualified.ClassName=comma,separated,values
        File temp = File.createTempFile("readoptions", ".txt");
        temp.deleteOnExit();

        try (FileWriter writer = new FileWriter(temp)) {
            // a valid class name – java.lang.String
            writer.write("java.lang.String=alpha,beta,gamma\n");
            // an invalid class name – should be ignored by the loader
            writer.write("non.existent.Class=foo,bar\n");
        }

        // Invoke the method under test
        Map<Class<?>, Set<String>> result = ReadOptionsBuilder.loadClassToSetOfStrings(temp.getAbsolutePath());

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
