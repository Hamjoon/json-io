package com.cedarsoftware.io;

import com.cedarsoftware.io.MetaUtils;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.InputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.Arrays;

/**
 * Tests for {@link MetaUtils#loadResourceAsBytes(String)}.
 */
public class MetaUtils_loadResourceAsBytes_25_STest {

    @Test
    public void testLoadResourceAsBytes() throws IOException {
        // Resource that is guaranteed to be on the classpath: the MetaUtils class file itself.
        String resourcePath = "com/cedarsoftware/io/MetaUtils.class";

        // Load the bytes using the method under test.
        byte[] loadedBytes = MetaUtils.loadResourceAsBytes(resourcePath);
        assertNotNull("loadResourceAsBytes should not return null for an existing resource", loadedBytes);
        assertTrue("Loaded byte array should not be empty", loadedBytes.length > 0);

        // Load the same resource directly via the class loader for verification.
        byte[] expectedBytes = readAllBytesFromClassLoader(resourcePath);
        assertNotNull("Direct class‑loader read should not return null", expectedBytes);
        assertTrue("Direct class‑loader read should not be empty", expectedBytes.length > 0);

        // Verify that both byte arrays are identical.
        assertArrayEquals("Bytes returned by loadResourceAsBytes must match the raw class‑loader bytes",
                expectedBytes, loadedBytes);
    }

    /**
     * Helper that reads the entire contents of a resource from the current thread's context
     * class loader into a byte array.
     */
    private static byte[] readAllBytesFromClassLoader(String resource) throws IOException {
        try (InputStream is = Thread.currentThread().getContextClassLoader().getResourceAsStream(resource)) {
            if (is == null) {
                return null;
            }
            ByteArrayOutputStream buffer = new ByteArrayOutputStream();
            byte[] tmp = new byte[4096];
            int read;
            while ((read = is.read(tmp)) != -1) {
                buffer.write(tmp, 0, read);
            }
            return buffer.toByteArray();
        }
    }
}
