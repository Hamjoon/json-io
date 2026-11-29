package com.cedarsoftware.io;

import com.cedarsoftware.io.MetaUtils;
import com.cedarsoftware.io.JsonIoException;
import org.junit.Test;
import static org.junit.Assert.*;

public class MetaUtils_loadResourceAsString_24_SBDTest {

    @Test
    public void testLoadResourceAsString() {
        // Positive case: load an existing resource (the MetaUtils class file itself).
        // The class file is binary, but loadResourceAsString will still return a non‑empty String.
        String content = MetaUtils.loadResourceAsString("com/cedarsoftware/io/MetaUtils.class");
        assertNotNull("Content should not be null for an existing resource", content);
        assertTrue("Content should have a length greater than zero", content.length() > 0);

        // Negative case: request a resource that does not exist and verify that a
        // JsonIoException (the exception thrown by MetaUtils) is raised.
        try {
            MetaUtils.loadResourceAsString("nonexistent_resource_12345.txt");
            fail("Expected JsonIoException for a missing resource");
        } catch (JsonIoException expected) {
            // Expected exception – test passes.
        }
    }
}
