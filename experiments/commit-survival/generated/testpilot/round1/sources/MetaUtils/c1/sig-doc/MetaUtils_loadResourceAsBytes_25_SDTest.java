package com.cedarsoftware.io;

import com.cedarsoftware.io.MetaUtils;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.io.InputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.Arrays;

/**
 * Tests for {@link MetaUtils#loadResourceAsBytes(String)}.
 */
public class MetaUtils_loadResourceAsBytes_25_SDTest {

    @Test
    public void testLoadResourceAsBytes() throws IOException {
        // Use a known class file that is guaranteed to be on the classpath.
        String resourceName = "com/cedarsoftware/io/MetaUtils.class";

        // Load bytes via the method under test.
        byte[] metaUtilsBytes = MetaUtils.loadResourceAsBytes(resourceName);
        assertNotNull("Returned byte array should not be null", metaUtilsBytes);
        assertTrue("Returned byte array should have content", metaUtilsBytes.length > 0);

        // Load the same resource directly via the class loader for verification.
        try (InputStream is = Thread.currentThread().getContextClassLoader().getResourceAsStream(resourceName)) {
            assertNotNull("Resource stream should be found via class loader", is);
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            byte[] buffer = new byte[4096];
            int read;
            while ((read = is.read(buffer)) != -1) {
                baos.write(buffer, 0, read);
            }
            byte[] expectedBytes = baos.toByteArray();

            // Verify that both byte arrays are identical.
            assertThat("Byte arrays loaded by MetaUtils and by ClassLoader should be equal",
                    Arrays.equals(metaUtilsBytes, expectedBytes), Matchers.is(true));
        }
    }
}
