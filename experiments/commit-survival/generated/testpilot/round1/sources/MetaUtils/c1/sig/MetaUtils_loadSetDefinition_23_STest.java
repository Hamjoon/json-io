package com.cedarsoftware.io;

import com.cedarsoftware.io.MetaUtils;
import org.junit.Test;

import java.util.Set;

import static org.junit.Assert.*;

public class MetaUtils_loadSetDefinition_23_STest {

    @Test
    public void testLoadSetDefinition() {
        // Use a resource name that is guaranteed not to exist on the classpath.
        String bogusResource = "this_resource_does_not_exist_1234567890.txt";

        Set<String> result = MetaUtils.loadSetDefinition(bogusResource);

        // The contract of loadSetDefinition is to return a non‑null, empty Set when the
        // resource cannot be found or cannot be read.
        assertNotNull("Resulting Set should never be null", result);
        assertTrue("Resulting Set should be empty for a missing resource", result.isEmpty());
    }
}
