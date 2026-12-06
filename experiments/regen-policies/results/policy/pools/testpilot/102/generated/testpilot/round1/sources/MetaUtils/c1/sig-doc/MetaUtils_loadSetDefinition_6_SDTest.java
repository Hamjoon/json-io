package com.cedarsoftware.io;

import com.cedarsoftware.io.MetaUtils;
import org.junit.Test;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.Set;

import static org.junit.Assert.*;

public class MetaUtils_loadSetDefinition_6_SDTest {

    @Test
    public void testLoadSetDefinition() {
        // The name of the pseudo‑resource that MetaUtils will try to load.
        final String resourceName = "testSetDefinition.txt";

        // Content mimicking a real definition file:
        //   - lines starting with '#' are comments and must be ignored
        //   - blank lines are ignored
        //   - surrounding whitespace is trimmed
        final String fileContent =
                "# This is a comment line\n" +
                "value1\n" +
                "\n" +                     // blank line
                "   value2   \n" +         // leading/trailing spaces
                "# another comment\n" +
                "value3\n";

        // Save the original context class loader so we can restore it later.
        final ClassLoader originalLoader = Thread.currentThread().getContextClassLoader();

        // Create a custom ClassLoader that returns the above content when the
        // requested resource name matches `resourceName`.
        ClassLoader mockLoader = new ClassLoader(originalLoader) {
            @Override
            public InputStream getResourceAsStream(String name) {
                if (resourceName.equals(name)) {
                    return new ByteArrayInputStream(fileContent.getBytes(StandardCharsets.UTF_8));
                }
                // delegate to the parent for any other resources
                return super.getResourceAsStream(name);
            }
        };

        try {
            // Install the mock loader as the thread‑context loader.
            Thread.currentThread().setContextClassLoader(mockLoader);

            // Invoke the method under test.
            Set<String> result = MetaUtils.loadSetDefinition(resourceName);

            // Verify that the set contains exactly the three non‑comment, non‑blank values,
            // with whitespace trimmed.
            assertNotNull("Resulting set should not be null", result);
            assertEquals("Set should contain exactly three entries", 3, result.size());
            assertTrue("Set should contain 'value1'", result.contains("value1"));
            assertTrue("Set should contain 'value2' (trimmed)", result.contains("value2"));
            assertTrue("Set should contain 'value3'", result.contains("value3"));
        } finally {
            // Restore the original class loader to avoid side effects on other tests.
            Thread.currentThread().setContextClassLoader(originalLoader);
        }
    }
}
