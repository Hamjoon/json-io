package com.cedarsoftware.io;

import com.cedarsoftware.io.MetaUtils;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link MetaUtils#loadMapDefinition(String)}.
 *
 * The implementation of {@code loadMapDefinition} returns an empty map when the supplied
 * resource name cannot be found on the classpath. This test verifies that behaviour.
 */
public class MetaUtils_loadMapDefinition_5_STest {

    @Test
    public void testLoadMapDefinition() {
        // Use a resource name that is guaranteed not to exist.
        String missingResource = "this/resource/does/not/exist.txt";

        // Call the method under test.
        Map<String, String> result = MetaUtils.loadMapDefinition(missingResource);

        // Verify that the result is a non‑null, empty map.
        assertNotNull("Resulting map should never be null", result);
        assertThat("Map should be empty when resource is missing", result.entrySet(),
                Matchers.empty());
    }
}
