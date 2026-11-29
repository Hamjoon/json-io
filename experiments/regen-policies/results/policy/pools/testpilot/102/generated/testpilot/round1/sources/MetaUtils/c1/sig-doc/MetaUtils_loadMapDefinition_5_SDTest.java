package com.cedarsoftware.io;

import com.cedarsoftware.io.MetaUtils;
import org.junit.Test;

import java.util.Map;

import static org.junit.Assert.*;

public class MetaUtils_loadMapDefinition_5_SDTest {

    @Test
    public void testLoadMapDefinition() {
        // Provide a resource name that is guaranteed not to exist on the classpath.
        // According to MetaUtils implementation, a missing resource should result in an empty map.
        String missingResource = "this/resource/does/not/exist.properties";

        Map<String, String> result = MetaUtils.loadMapDefinition(missingResource);

        // The method should never return null; it should return an empty map for missing resources.
        assertNotNull("Resulting map should not be null", result);
        assertTrue("Resulting map should be empty when the resource cannot be found", result.isEmpty());
    }
}
