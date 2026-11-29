package com.cedarsoftware.io;

import com.cedarsoftware.io.MetaUtils;
import org.junit.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Set;

import static org.junit.Assert.*;

public class MetaUtils_loadSetDefinition_6_SDTest {

    @Test
    public void testLoadSetDefinition() throws IOException {
        // Create a temporary file that mimics a Set‑style definition file.
        Path tempFile = Files.createTempFile("setDef", ".txt");
        try {
            // Write lines: comments start with '#', blank lines, and actual values.
            String content = String.join(System.lineSeparator(),
                    "# This is a comment line",
                    "valueOne",
                    "",
                    "   ",               // line with only whitespace
                    "valueTwo",
                    "# Another comment",
                    "valueThree",
                    "valueOne"           // duplicate to verify Set semantics
            );
            Files.writeString(tempFile, content);

            // Invoke the method under test.
            Set<String> result = MetaUtils.loadSetDefinition(tempFile.toString());

            // Verify that only the non‑comment, non‑blank lines are present,
            // duplicates are eliminated, and order is not significant.
            assertNotNull("Resulting set should not be null", result);
            assertEquals("Set should contain exactly three distinct values", 3, result.size());
            assertTrue("Set should contain 'valueOne'", result.contains("valueOne"));
            assertTrue("Set should contain 'valueTwo'", result.contains("valueTwo"));
            assertTrue("Set should contain 'valueThree'", result.contains("valueThree"));
            // Ensure comment lines and blank/whitespace lines are not present.
            assertFalse("Set should not contain comment lines", result.contains("# This is a comment line"));
            assertFalse("Set should not contain empty string", result.contains(""));
            assertFalse("Set should not contain whitespace‑only string", result.contains("   "));
        } finally {
            // Clean up the temporary file.
            Files.deleteIfExists(tempFile);
        }
    }
}
