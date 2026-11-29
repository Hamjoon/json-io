package com.cedarsoftware.io;

import com.cedarsoftware.io.MetaUtils;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.io.File;
import java.net.URL;
import java.net.URISyntaxException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Set;

/**
 * Tests for {@link MetaUtils#loadSetDefinition(String)}.
 */
public class MetaUtils_loadSetDefinition_23_SDTest {

    @Test
    public void testLoadSetDefinition() throws Exception {
        // ----- Arrange -------------------------------------------------------
        // Build a resource name that matches the package structure of this test class.
        String resourceName = "com/cedarsoftware/io/MetaUtils_loadSetDefinition_23_SDTest_resource.txt";

        // Locate the root of the class‑path (e.g. target/test-classes) at runtime.
        URL rootUrl = MetaUtils_loadSetDefinition_23_SDTest.class.getClassLoader().getResource("");
        assertNotNull("Unable to locate class‑path root", rootUrl);
        File rootDir = new File(rootUrl.toURI());

        // Create the resource file inside the class‑path so that MetaUtils can find it.
        File resourceFile = new File(rootDir, resourceName);
        resourceFile.getParentFile().mkdirs();

        // Content: comments, blank lines and three real values.
        String content = ""
                + "# This is a comment line and should be ignored\n"
                + "value1\n"
                + "\n"
                + "value2\n"
                + "   # another comment after spaces\n"
                + "value3\n"
                + "\n";

        Files.write(resourceFile.toPath(), content.getBytes(StandardCharsets.UTF_8));

        try {
            // ----- Act ---------------------------------------------------------
            Set<String> result = MetaUtils.loadSetDefinition(resourceName);

            // ----- Assert ------------------------------------------------------
            assertNotNull("Resulting set must not be null", result);
            assertEquals("Set should contain exactly three entries", 3, result.size());
            assertThat("Set should contain the expected values (order not important)",
                    result, Matchers.containsInAnyOrder("value1", "value2", "value3"));
        } finally {
            // ----- Cleanup ------------------------------------------------------
            // Delete the temporary resource file after the test.
            Files.deleteIfExists(resourceFile.toPath());
        }
    }
}
