package com.cedarsoftware.io;

import com.cedarsoftware.io.MetaUtils;
import org.junit.Test;
import static org.junit.Assert.*;

public class MetaUtils_loadResourceAsBytes_25_SBDTest {

    @Test
    public void testLoadResourceAsBytes() {
        // The .class file for MetaUtils is guaranteed to be on the classpath.
        // Use its resource name to load the raw bytes.
        String resourceName = "com/cedarsoftware/io/MetaUtils.class";

        byte[] bytes = MetaUtils.loadResourceAsBytes(resourceName);

        // Verify that we actually got data back.
        assertNotNull("Returned byte array should not be null", bytes);
        assertTrue("Returned byte array should contain data", bytes.length > 0);

        // Verify that the content looks like a Java class file (starts with 0xCAFEBABE).
        assertEquals("First byte should be 0xCA", (byte) 0xCA, bytes[0]);
        assertEquals("Second byte should be 0xFE", (byte) 0xFE, bytes[1]);
        assertEquals("Third byte should be 0xBA", (byte) 0xBA, bytes[2]);
        assertEquals("Fourth byte should be 0xBE", (byte) 0xBE, bytes[3]);
    }
}
