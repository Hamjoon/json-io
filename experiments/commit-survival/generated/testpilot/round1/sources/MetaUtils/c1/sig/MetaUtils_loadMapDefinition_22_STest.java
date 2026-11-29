package com.cedarsoftware.io;

import com.cedarsoftware.io.MetaUtils;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;

public class MetaUtils_loadMapDefinition_22_STest {

    @Test
    public void testLoadMapDefinition() {
        // Use a resource name that is guaranteed not to exist on the classpath.
        String missingResource = "nonexistent_resource_12345.txt";

        // Call the method under test.
        Map<String, String> result = MetaUtils.loadMapDefinition(missingResource);

        // Verify that the method never returns null and returns an empty map for a missing resource.
        assertNotNull("Resulting map should never be null", result);
        assertTrue("Resulting map should be empty when the resource cannot be found", result.isEmpty());
    }
}
