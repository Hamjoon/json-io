package com.cedarsoftware.io;

import com.cedarsoftware.io.MetaUtils;
import com.cedarsoftware.io.JsonIoException;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class MetaUtils_loadResourceAsBytes_25_SBTest {

    @Test
    public void testLoadResourceAsBytes() {
        // Verify that a known class file can be loaded as bytes
        byte[] data = MetaUtils.loadResourceAsBytes("com/cedarsoftware/io/MetaUtils.class");
        assertNotNull("Returned byte array should not be null", data);
        assertTrue("Returned byte array should contain data", data.length > 0);

        // Verify that requesting a non‑existent resource throws the expected exception
        try {
            MetaUtils.loadResourceAsBytes("nonexistent/resource.xyz");
            fail("Expected JsonIoException to be thrown for missing resource");
        } catch (JsonIoException e) {
            // The actual message from MetaUtils is "Error reading resource: <path>"
            assertThat(e.getMessage(), Matchers.containsString("Error reading resource"));
        }
    }
}
