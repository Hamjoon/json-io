package com.cedarsoftware.io;

import com.cedarsoftware.io.MetaUtils;
import org.junit.Test;

import java.util.Map;

import static org.junit.Assert.*;

public class MetaUtils_loadMapDefinition_5_SDTest {

    /**
     * The current implementation of {@link MetaUtils#loadMapDefinition(String)} throws an
     * {@link IllegalArgumentException} when the supplied resource cannot be found.
     * This test verifies that behaviour.
     */
    @Test(expected = IllegalArgumentException.class)
    public void testLoadMapDefinition_missingResourceThrows() {
        // Attempt to load a resource that does not exist.
        String missingResource = "this_resource_does_not_exist_12345.properties";

        // The call must throw IllegalArgumentException.
        Map<String, String> result = MetaUtils.loadMapDefinition(missingResource);

        // The following assertions are never reached, but are kept to make the intent clear
        // in case the implementation changes in the future.
        assertNotNull("The returned map should never be null, even for a missing resource.", result);
        assertTrue("The map should be empty when the resource cannot be located.", result.isEmpty());
    }
}
