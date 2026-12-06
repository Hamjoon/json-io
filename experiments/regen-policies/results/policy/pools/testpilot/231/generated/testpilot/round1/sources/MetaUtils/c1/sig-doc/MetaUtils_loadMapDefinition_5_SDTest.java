package com.cedarsoftware.io;

import com.cedarsoftware.io.MetaUtils;
import org.junit.Test;

import java.util.Map;

import static org.junit.Assert.*;

public class MetaUtils_loadMapDefinition_5_SDTest {

    @Test
    public void testLoadMapDefinition() {
        // Attempt to load a resource that does not exist.
        // According to the contract of MetaUtils.loadMapDefinition,
        // a missing resource should result in an empty (but non‑null) map.
        String missingResource = "this_resource_does_not_exist_12345.properties";

        Map<String, String> result = MetaUtils.loadMapDefinition(missingResource);

        // Verify that the method never returns null.
        assertNotNull("The returned map should never be null, even for a missing resource.", result);
        // Verify that the map is empty because the resource could not be found.
        assertTrue("The map should be empty when the resource cannot be located.", result.isEmpty());
    }
}
