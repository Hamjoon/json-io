package com.cedarsoftware.io;

import com.cedarsoftware.io.MetaUtils;
import org.junit.Test;

/**
 * Tests for {@link MetaUtils#loadMapDefinition(String)} when the requested resource does not exist.
 * The current implementation throws an {@link IllegalArgumentException} in this case,
 * so the test verifies that the exception is indeed raised.
 */
public class MetaUtils_loadMapDefinition_5_STest {

    @Test(expected = IllegalArgumentException.class)
    public void testLoadMapDefinition_missingResourceThrowsException() {
        // Attempt to load a resource that does not exist.
        // The method is expected to throw IllegalArgumentException.
        MetaUtils.loadMapDefinition("nonexistent_resource_12345.txt");
    }
}
