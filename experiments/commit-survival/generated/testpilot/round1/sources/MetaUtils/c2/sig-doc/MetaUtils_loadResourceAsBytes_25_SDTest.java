package com.cedarsoftware.io;

import com.cedarsoftware.io.MetaUtils;
import org.junit.Test;
import static org.junit.Assert.*;

public class MetaUtils_loadResourceAsBytes_25_SDTest {

    @Test
    public void testLoadResourceAsBytes() {
        // Use the class file of MetaUtils itself as a known resource on the classpath.
        String resourceName = MetaUtils.class.getName().replace('.', '/') + ".class";

        // Call the method under test.
        byte[] data = MetaUtils.loadResourceAsBytes(resourceName);

        // Verify that data was actually read.
        assertNotNull("Returned byte array should not be null", data);
        assertTrue("Returned byte array should contain data", data.length > 0);

        // Verify that the first four bytes correspond to the Java class file magic number 0xCAFEBABE.
        int magic = ((data[0] & 0xFF) << 24) |
                    ((data[1] & 0xFF) << 16) |
                    ((data[2] & 0xFF) << 8)  |
                    (data[3] & 0xFF);
        assertEquals("First four bytes should be the class file magic number", 0xCAFEBABE, magic);
    }
}
