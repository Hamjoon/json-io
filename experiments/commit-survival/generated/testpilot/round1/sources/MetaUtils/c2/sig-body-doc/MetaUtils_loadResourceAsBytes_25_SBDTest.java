package com.cedarsoftware.io;

import com.cedarsoftware.io.MetaUtils;
import com.cedarsoftware.util.io.JsonIoException;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class MetaUtils_loadResourceAsBytes_25_SBDTest {

    @Test
    public void testLoadResourceAsBytes() {
        // ----- Positive case: load an existing class file as a resource -----
        // The compiled class file for MetaUtils is guaranteed to be on the classpath.
        String existingResource = "com/cedarsoftware/io/MetaUtils.class";
        byte[] bytes = MetaUtils.loadResourceAsBytes(existingResource);
        assertNotNull("Returned byte array should not be null for existing resource", bytes);
        assertTrue("Returned byte array should contain data", bytes.length > 0);

        // ----- Negative case: request a non‑existent resource and verify exception -----
        String missingResource = "nonexistent_resource_12345.xyz";
        try {
            MetaUtils.loadResourceAsBytes(missingResource);
            fail("Expected JsonIoException to be thrown for missing resource");
        } catch (JsonIoException e) {
            // Verify that the exception message mentions the missing resource name
            assertThat(e.getMessage(), Matchers.containsString("Resource not found"));
            assertThat(e.getMessage(), Matchers.containsString(missingResource));
        }
    }
}
