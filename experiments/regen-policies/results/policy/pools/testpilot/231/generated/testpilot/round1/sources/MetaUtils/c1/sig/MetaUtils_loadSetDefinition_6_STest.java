package com.cedarsoftware.io;

import com.cedarsoftware.io.MetaUtils;
import org.junit.Test;
import java.util.Set;
import static org.junit.Assert.*;

public class MetaUtils_loadSetDefinition_6_STest {

    @Test
    public void testLoadSetDefinition() {
        // Attempt to load a resource that does not exist.
        // According to MetaUtils.loadSetDefinition contract, it should return a non‑null,
        // empty Set when the resource cannot be found.
        Set<String> result = MetaUtils.loadSetDefinition("nonexistent_resource_12345.txt");
        assertNotNull("Resulting set should never be null", result);
        assertTrue("Resulting set should be empty for a missing resource", result.isEmpty());
    }
}
