package com.cedarsoftware.io;

import com.cedarsoftware.io.MetaUtils;
import org.junit.Test;

import java.io.IOException;
import java.net.URISyntaxException;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Set;

import static org.junit.Assert.*;

public class MetaUtils_loadSetDefinition_6_SDTest {

    @Test
    public void testLoadSetDefinition() throws IOException, URISyntaxException {
        // Determine the root of the class‑path (the directory that the test classes are loaded from)
        URL classPathRootUrl = MetaUtils_loadSetDefinition_6_SDTest.class.getClassLoader().getResource("");
        assertNotNull("Unable to locate class‑path root", classPathRootUrl);
        Path classPathRoot = Path.of(classPathRootUrl.toURI());

        // Create a temporary resource file inside the class‑path so that MetaUtils can find it.
        Path resourceFile = classPathRoot.resolve("setDef.txt");
        try {
            // Write the test data – comments, blank lines, whitespace‑only lines and duplicates.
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
            Files.writeString(resourceFile, content);

            // Invoke the method under test.  The method expects a resource name that can be
            // located on the class‑path, not an arbitrary file system path.
            Set<String> result = MetaUtils.loadSetDefinition("setDef.txt");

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
            // Clean up the temporary resource file.
            Files.deleteIfExists(resourceFile);
        }
    }
}
