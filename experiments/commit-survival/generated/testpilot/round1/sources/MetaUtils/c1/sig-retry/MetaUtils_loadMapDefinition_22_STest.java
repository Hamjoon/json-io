package com.cedarsoftware.io;

import com.cedarsoftware.io.MetaUtils;
import com.cedarsoftware.io.JsonIoException;
import org.junit.Test;
import static org.junit.Assert.*;

public class MetaUtils_loadMapDefinition_22_STest {

    /**
     * Verify that {@link MetaUtils#loadMapDefinition(String)} throws a {@link JsonIoException}
     * when the supplied resource cannot be found on the classpath.
     */
    @Test(expected = JsonIoException.class)
    public void testLoadMapDefinition_missingResource() {
        // Use a resource name that is guaranteed not to exist on the classpath.
        String missingResource = "nonexistent_resource_12345.txt";

        // This call should throw JsonIoException because the resource does not exist.
        MetaUtils.loadMapDefinition(missingResource);

        // No further assertions are required – the test will pass if the exception is thrown.
    }
}
