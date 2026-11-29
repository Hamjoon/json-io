package com.cedarsoftware.io;

import com.cedarsoftware.io.MetaUtils;
import org.junit.Test;

import java.util.Set;

import static org.junit.Assert.*;

public class MetaUtils_loadSetDefinition_6_STest {

    @Test
    public void testLoadSetDefinition() {
        // The library ships with a resource file named "setdef.txt" that lists
        // the fully‑qualified class names of Set implementations that the
        // serializer recognises.  Loading this resource should return a non‑null,
        // non‑empty Set containing at least one known implementation.
        Set<String> definitions = MetaUtils.loadSetDefinition("setdef.txt");

        // Verify the method never returns null.
        assertNotNull("loadSetDefinition should never return null", definitions);

        // The resource must contain at least one entry.
        assertFalse("The set definition resource should contain entries", definitions.isEmpty());

        // A well‑known entry that is present in the default resource.
        assertTrue("Expected java.util.HashSet to be present in the definitions",
                definitions.contains("java.util.HashSet"));
    }
}
