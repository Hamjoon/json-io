package com.cedarsoftware.io;

import org.junit.Test;

import java.util.Set;

import static org.junit.Assert.*;

public class MetaUtils_loadSetDefinition_6_STest {

    @Test
    public void testLoadSetDefinition() {
        // The resource file "setdef.txt" lives in the same package as MetaUtils.
        // Load it using the fully‑qualified resource path.
        Set<String> definitions = MetaUtils.loadSetDefinition("com/cedarsoftware/io/setdef.txt");

        // Verify the method never returns null.
        assertNotNull("loadSetDefinition should never return null", definitions);

        // The resource must contain at least one entry.
        assertFalse("The set definition resource should contain entries", definitions.isEmpty());

        // A well‑known entry that is present in the default resource.
        assertTrue("Expected java.util.HashSet to be present in the definitions",
                definitions.contains("java.util.HashSet"));
    }
}
