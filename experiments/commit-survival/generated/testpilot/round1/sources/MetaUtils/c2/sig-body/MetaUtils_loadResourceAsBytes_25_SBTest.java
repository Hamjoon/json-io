package com.cedarsoftware.io;

import com.cedarsoftware.io.MetaUtils;
import com.cedarsoftware.util.io.JsonIoException;
import org.junit.Test;
import static org.junit.Assert.*;

public class MetaUtils_loadResourceAsBytes_25_SBTest {

    @Test
    public void testLoadResourceAsBytes() {
        // ---- Positive case: load an existing class file as a resource ----
        // The MetaUtils class itself is guaranteed to be on the classpath.
        String existingResource = "com/cedarsoftware/io/MetaUtils.class";
        byte[] data = MetaUtils.loadResourceAsBytes(existingResource);
        assertNotNull("Returned byte array should not be null for existing resource", data);
        assertTrue("Returned byte array should contain data for existing resource", data.length > 0);

        // ---- Negative case: request a non‑existent resource and expect JsonIoException ----
        String missingResource = "nonexistent_resource_12345.xyz";
        try {
            MetaUtils.loadResourceAsBytes(missingResource);
            fail("Expected JsonIoException to be thrown for missing resource");
        } catch (JsonIoException e) {
            // Verify that the exception message contains the resource name
            assertTrue("Exception message should mention the missing resource name",
                    e.getMessage().contains(missingResource));
        }
    }
}
