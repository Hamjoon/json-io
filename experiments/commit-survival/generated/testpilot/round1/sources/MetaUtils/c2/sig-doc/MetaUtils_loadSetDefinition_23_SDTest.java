package com.cedarsoftware.io;

import com.cedarsoftware.io.MetaUtils;
import org.junit.Test;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.util.Set;
import java.util.HashSet;

import static org.junit.Assert.*;

public class MetaUtils_loadSetDefinition_23_SDTest {

    @Test
    public void testLoadSetDefinition() throws IOException {
        // Create a temporary file that will act as the resource
        File temp = File.createTempFile("setDef", ".txt");
        temp.deleteOnExit();

        // Write test data: comments, blank lines, duplicates, and normal values
        try (FileWriter writer = new FileWriter(temp)) {
            writer.write("# This is a comment line and should be ignored\n");
            writer.write("value1\n");
            writer.write("\n");                     // blank line – should be ignored
            writer.write("value2\n");
            writer.write("value2\n");               // duplicate – set should keep only one
            writer.write("# Another comment\n");
            writer.write("value3\n");
            writer.write("   \n");                 // line with only whitespace – ignored
        }

        // Invoke the method under test
        Set<String> result = MetaUtils.loadSetDefinition(temp.getAbsolutePath());

        // Build the expected set
        Set<String> expected = new HashSet<>();
        expected.add("value1");
        expected.add("value2");
        expected.add("value3");

        // Verify the result matches expectations
        assertEquals("The loaded set should contain exactly the non‑comment, non‑blank lines without duplicates",
                     expected, result);
    }
}
