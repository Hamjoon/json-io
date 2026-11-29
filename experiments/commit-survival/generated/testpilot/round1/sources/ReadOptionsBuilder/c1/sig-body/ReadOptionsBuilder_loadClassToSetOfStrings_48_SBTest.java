package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.util.Map;
import java.util.Set;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_loadClassToSetOfStrings_48_SBTest {

    @Test
    public void testLoadClassToSetOfStrings() throws Exception {
        // -----------------------------------------------------------------
        // 1) Create a temporary definition file that mimics the expected format:
        //    each line:  fully.qualified.ClassName=comma,separated,values
        // -----------------------------------------------------------------
        File tempFile = File.createTempFile("classToSet", ".txt");
        tempFile.deleteOnExit();

        try (BufferedWriter bw = new BufferedWriter(new FileWriter(tempFile))) {
            // a valid class – java.lang.String – should be loaded.
            bw.write("java.lang.String=alpha,beta,gamma");
            bw.newLine();
            // an invalid class – should be ignored silently.
            bw.write("com.this.does.NotExist=one,two");
            bw.newLine();
        }

        // -----------------------------------------------------------------
        // 2) Invoke the method under test.
        // -----------------------------------------------------------------
        Map<Class<?>, Set<String>> result = ReadOptionsBuilder.loadClassToSetOfStrings(tempFile.getAbsolutePath());

        // -----------------------------------------------------------------
        // 3) Verify the map contains only the valid class entry.
        // -----------------------------------------------------------------
        assertNotNull("Result map must not be null", result);
        assertEquals("Only one valid class should be present", 1, result.size());

        // The key must be java.lang.String.class
        assertTrue("Result must contain java.lang.String as a key", result.containsKey(String.class));

        Set<String> values = result.get(String.class);
        assertNotNull("Value set for String.class must not be null", values);
        // The set should contain exactly the three entries we wrote, order is irrelevant.
        assertEquals("String.class set should contain three elements", 3, values.size());
        assertTrue("Set must contain 'alpha'", values.contains("alpha"));
        assertTrue("Set must contain 'beta'", values.contains("beta"));
        assertTrue("Set must contain 'gamma'", values.contains("gamma"));
    }
}
