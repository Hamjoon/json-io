package com.cedarsoftware.io;

import com.cedarsoftware.io.MetaUtils;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;

/**
 * Tests for {@link MetaUtils#loadMapDefinition(String)}.
 *
 * The implementation of {@code loadMapDefinition} throws an {@link IllegalArgumentException}
 * when the supplied resource name cannot be found on the classpath. This test verifies that
 * behaviour.
 */
public class MetaUtils_loadMapDefinition_5_STest {

    @Test
    public void testLoadMapDefinition_missingResource_throwsException() {
        // Use a resource name that is guaranteed not to exist.
        String missingResource = "this/resource/does/not/exist.txt";

        try {
            // Call the method under test – it should throw.
            MetaUtils.loadMapDefinition(missingResource);
            fail("Expected IllegalArgumentException for missing resource");
        } catch (IllegalArgumentException e) {
            // Verify that the exception message mentions the missing resource.
            assertThat(e.getMessage(), Matchers.containsString(missingResource));
        }
    }
}
