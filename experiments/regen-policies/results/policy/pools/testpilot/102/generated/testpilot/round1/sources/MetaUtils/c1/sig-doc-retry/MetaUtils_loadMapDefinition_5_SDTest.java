package com.cedarsoftware.io;

import com.cedarsoftware.io.MetaUtils;
import org.junit.Test;

import static org.junit.Assert.*;

public class MetaUtils_loadMapDefinition_5_SDTest {

    @Test
    public void testLoadMapDefinition_missingResource() {
        // Provide a resource name that is guaranteed not to exist on the classpath.
        // MetaUtils.loadMapDefinition throws an IllegalArgumentException when the resource cannot be found.
        String missingResource = "this/resource/does/not/exist.properties";

        IllegalArgumentException thrown = assertThrows(
                IllegalArgumentException.class,
                () -> MetaUtils.loadMapDefinition(missingResource));

        // Verify that the exception message mentions the missing resource.
        assertTrue("Exception message should contain the missing resource name",
                thrown.getMessage().contains(missingResource));
    }
}
