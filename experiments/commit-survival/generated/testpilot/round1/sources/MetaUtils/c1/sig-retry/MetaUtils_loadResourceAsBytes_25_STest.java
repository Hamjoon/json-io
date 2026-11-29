package com.cedarsoftware.io;

import com.cedarsoftware.io.MetaUtils;
import com.cedarsoftware.io.JsonIoException;
import org.junit.Test;

import static org.junit.Assert.*;

public class MetaUtils_loadResourceAsBytes_25_STest {

    @Test
    public void testLoadExistingResourceAsBytes() {
        // Existing resource: the MetaUtils class file itself should be on the classpath.
        String existingResource = "com/cedarsoftware/io/MetaUtils.class";
        byte[] bytes = MetaUtils.loadResourceAsBytes(existingResource);
        assertNotNull("Bytes should not be null for an existing resource", bytes);
        assertTrue("Bytes length should be greater than zero for an existing resource", bytes.length > 0);
    }

    @Test(expected = JsonIoException.class)
    public void testLoadMissingResourceThrowsException() {
        // Non‑existent resource: MetaUtils is expected to throw JsonIoException.
        String missingResource = "com/cedarsoftware/io/does_not_exist.xyz";
        MetaUtils.loadResourceAsBytes(missingResource);
    }
}
