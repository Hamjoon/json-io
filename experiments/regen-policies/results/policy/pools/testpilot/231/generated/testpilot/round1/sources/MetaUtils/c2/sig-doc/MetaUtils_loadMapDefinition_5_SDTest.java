package com.cedarsoftware.io;

import com.cedarsoftware.io.MetaUtils;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;
import java.io.InputStream;
import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;

/**
 * Tests for {@link MetaUtils#loadMapDefinition(String)}.
 */
public class MetaUtils_loadMapDefinition_5_SDTest {

    @Test
    public void testLoadMapDefinition() throws Exception {
        // The name of the pseudo‑resource that the test will request.
        final String resourceName = "testMap.properties";

        // Content mimicking a typical .properties file.
        final String fileContent =
                "# This is a comment line and should be ignored\n" +
                "key1 = value1\n" +
                "   key2=   value2   \n" +          // leading/trailing whitespace should be trimmed
                "\n" +                               // blank line should be ignored
                "key3=value3\n" +
                "invalidLineWithoutEquals\n";        // malformed line should be ignored

        // Custom ClassLoader that returns the above content when the requested resource matches.
        ClassLoader original = Thread.currentThread().getContextClassLoader();
        ClassLoader testLoader = new ClassLoader(original) {
            @Override
            public InputStream getResourceAsStream(String name) {
                if (resourceName.equals(name)) {
                    return new ByteArrayInputStream(fileContent.getBytes(StandardCharsets.UTF_8));
                }
                return super.getResourceAsStream(name);
            }
        };

        try {
            // Install the test ClassLoader.
            Thread.currentThread().setContextClassLoader(testLoader);

            // Invoke the method under test.
            Map<String, String> result = MetaUtils.loadMapDefinition(resourceName);

            // Verify that only the three well‑formed key/value pairs are present.
            assertNotNull("Resulting map must not be null", result);
            assertEquals("Map should contain exactly three entries", 3, result.size());

            assertEquals("value1", result.get("key1"));
            assertEquals("value2", result.get("key2"));
            assertEquals("value3", result.get("key3"));

            // Ensure that malformed line and comment are not present.
            assertFalse("Map must not contain a key for the malformed line", result.containsKey("invalidLineWithoutEquals"));
            assertFalse("Map must not contain a key for the comment line", result.containsKey("# This is a comment line and should be ignored"));
        } finally {
            // Restore the original ClassLoader to avoid side effects on other tests.
            Thread.currentThread().setContextClassLoader(original);
        }
    }
}
