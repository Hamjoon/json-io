package com.cedarsoftware.io;

import com.cedarsoftware.io.MetaUtils;
import com.cedarsoftware.io.JsonIoException;
import org.junit.Test;
import static org.junit.Assert.*;

public class MetaUtils_loadResourceAsString_24_SBTest {

    @Test
    public void testLoadResourceAsString() {
        // Arrange: a resource name that is guaranteed not to exist on the classpath
        String missingResource = "this/resource/does/not/exist_12345.txt";

        // Act & Assert: MetaUtils.loadResourceAsString should throw a JsonIoException
        try {
            MetaUtils.loadResourceAsString(missingResource);
            fail("Expected JsonIoException to be thrown for missing resource");
        } catch (JsonIoException e) {
            // Verify that the exception message mentions the missing resource name
            assertTrue("Exception message should contain the missing resource name",
                    e.getMessage().contains(missingResource));
        }
    }
}
