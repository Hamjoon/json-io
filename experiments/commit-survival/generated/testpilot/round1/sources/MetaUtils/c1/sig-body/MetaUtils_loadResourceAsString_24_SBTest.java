package com.cedarsoftware.io;

import com.cedarsoftware.io.MetaUtils;
import org.junit.Test;
import static org.junit.Assert.*;

public class MetaUtils_loadResourceAsString_24_SBTest {

    @Test
    public void testLoadResourceAsString() {
        // Arrange: a resource name that is guaranteed not to exist on the classpath
        String missingResource = "this/resource/does/not/exist_12345.txt";

        // Act & Assert: MetaUtils.loadResourceAsString should throw an IllegalArgumentException
        try {
            MetaUtils.loadResourceAsString(missingResource);
            fail("Expected IllegalArgumentException to be thrown for missing resource");
        } catch (IllegalArgumentException e) {
            // Verify that the exception message mentions the missing resource name
            assertTrue("Exception message should contain the missing resource name",
                    e.getMessage().contains(missingResource));
        }
    }
}
