package com.cedarsoftware.io;

import com.cedarsoftware.io.MetaUtils;
import org.junit.Test;

import java.util.Map;

import static org.junit.Assert.*;

public class MetaUtils_loadMapDefinition_5_STest {

    @Test
    public void testLoadMapDefinition() {
        // Attempt to load a resource that does not exist.
        // According to MetaUtils implementation, a missing resource should result in an empty map,
        // not a null reference or an exception.
        Map<String, String> result = MetaUtils.loadMapDefinition("nonexistent_resource_12345.txt");

        assertNotNull("The returned map should never be null", result);
        assertTrue("The map should be empty when the resource cannot be found", result.isEmpty());
    }
}
