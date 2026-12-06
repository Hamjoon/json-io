package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.util.Map;
import java.util.Set;

/**
 * Tests for {@link ReadOptionsBuilder#loadClassToSetOfStrings(String)}.
 */
public class ReadOptionsBuilder_loadClassToSetOfStrings_49_SBDTest {

    @Test
    public void testLoadClassToSetOfStrings() throws IOException {
        // Create a temporary file that mimics the expected map definition format.
        // Each line is "className=comma,separated,values"
        File temp = File.createTempFile("classMap", ".txt");
        temp.deleteOnExit();

        try (FileWriter writer = new FileWriter(temp)) {
            // An unknown class – should be ignored.
            writer.write("non.existent.Class=foo,bar\n");
            // The current test class – should be loaded and its values parsed.
            writer.write("com.cedarsoftware.io.ReadOptionsBuilder_loadClassToSetOfStrings_49_SBDTest=alpha,beta\n");
        }

        // Invoke the method under test.
        Map<Class<?>, Set<String>> result = ReadOptionsBuilder.loadClassToSetOfStrings(temp.getAbsolutePath());

        // Verify that the unknown class entry was skipped.
        assertThat(result.keySet(), Matchers.not(Matchers.hasItem((Class<?>) null)));

        // Verify that the map contains exactly one entry for this test class.
        assertEquals(1, result.size());

        // Retrieve the entry for this test class.
        Set<String> values = result.get(ReadOptionsBuilder_loadClassToSetOfStrings_49_SBDTest.class);
        assertNotNull("Expected entry for the test class", values);
        // Verify that the values were split correctly.
        assertThat(values, Matchers.containsInAnyOrder("alpha", "beta"));
    }
}
