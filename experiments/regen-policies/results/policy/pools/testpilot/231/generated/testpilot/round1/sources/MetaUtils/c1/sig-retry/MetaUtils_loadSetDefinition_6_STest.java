package com.cedarsoftware.io;

import com.cedarsoftware.io.MetaUtils;
import org.junit.Test;

/**
 * Tests for {@link MetaUtils#loadSetDefinition(String)}.
 * <p>
 * The current implementation throws an {@link IllegalArgumentException}
 * when the requested resource cannot be found. This test verifies that
 * behaviour.
 */
public class MetaUtils_loadSetDefinition_6_STest {

    @Test(expected = IllegalArgumentException.class)
    public void testLoadSetDefinition_missingResource() {
        // Attempt to load a resource that does not exist.
        // The method is expected to throw IllegalArgumentException.
        MetaUtils.loadSetDefinition("nonexistent_resource_12345.txt");
    }
}
