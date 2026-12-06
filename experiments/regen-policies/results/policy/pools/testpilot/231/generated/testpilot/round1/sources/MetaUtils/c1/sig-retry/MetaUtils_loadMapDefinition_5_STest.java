package com.cedarsoftware.io;

import com.cedarsoftware.io.MetaUtils;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.Map;

/**
 * Tests for {@link MetaUtils#loadMapDefinition(String)}.
 */
public class MetaUtils_loadMapDefinition_5_STest {

    @Test
    public void testLoadMapDefinition() {
        // --- Arrange ---------------------------------------------------------
        final String existingRes = "testMapDef.txt";
        final String missingRes  = "doesNotExist.txt";

        // custom ClassLoader that returns a predefined stream for `existingRes`
        ClassLoader original = Thread.currentThread().getContextClassLoader();
        ClassLoader testLoader = new ClassLoader() {
            @Override
            public InputStream getResourceAsStream(String name) {
                if (existingRes.equals(name)) {
                    String data = ""
                            + "# this is a comment line\n"
                            + "key1=value1\n"
                            + "\n"
                            + "key2 = value2   \n"
                            + "   key3=   value with spaces   \n"
                            + "# another comment\n";
                    return new ByteArrayInputStream(data.getBytes(StandardCharsets.UTF_8));
                }
                // delegate to parent for any other resource name
                return super.getResourceAsStream(name);
            }
        };
        Thread.currentThread().setContextClassLoader(testLoader);

        try {
            // --- Act -----------------------------------------------------------
            Map<String, String> resultExisting = MetaUtils.loadMapDefinition(existingRes);

            // --- Assert --------------------------------------------------------
            // existing resource should yield three entries, trimmed of whitespace
            assertThat(resultExisting.keySet(),
                    Matchers.containsInAnyOrder("key1", "key2", "key3"));
            assertEquals("value1", resultExisting.get("key1"));
            assertEquals("value2", resultExisting.get("key2"));
            assertEquals("value with spaces", resultExisting.get("key3"));
            assertEquals(3, resultExisting.size());

            // missing resource should throw IllegalArgumentException
            try {
                MetaUtils.loadMapDefinition(missingRes);
                fail("Expected IllegalArgumentException for missing resource");
            } catch (IllegalArgumentException expected) {
                // expected path – nothing to do
                assertTrue(expected.getMessage().contains("doesNotExist.txt"));
            }
        } finally {
            // Restore original class loader to avoid side‑effects for other tests
            Thread.currentThread().setContextClassLoader(original);
        }
    }
}
