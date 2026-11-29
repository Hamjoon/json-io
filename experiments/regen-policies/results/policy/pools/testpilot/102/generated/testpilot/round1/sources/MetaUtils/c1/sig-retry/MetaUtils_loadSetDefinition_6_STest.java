package com.cedarsoftware.io;

import com.cedarsoftware.io.MetaUtils;
import org.junit.Test;
import java.util.Set;
import static org.junit.Assert.*;

public class MetaUtils_loadSetDefinition_6_STest {

    @Test
    public void testLoadSetDefinition() {
        // ------------------------------------------------------------
        // Positive test – load a known resource that contains duplicate
        // entries and verify that the returned Set contains each entry
        // exactly once.
        // ------------------------------------------------------------
        // The test resource file must be placed on the test classpath at:
        //   src/test/resources/com/cedarsoftware/io/MetaUtils_loadSetDefinition_test.txt
        // with the following content (line‑separated):
        //   alpha
        //   beta
        //   alpha
        //
        // NOTE: The leading '/' is required so that the resource is looked up
        // from the root of the class‑path.
        Set<String> set = MetaUtils.loadSetDefinition(
                "/com/cedarsoftware/io/MetaUtils_loadSetDefinition_test.txt");
        assertNotNull("Resulting set should never be null", set);
        assertEquals("Duplicate entries should be eliminated", 2, set.size());
        assertTrue("Set should contain 'alpha'", set.contains("alpha"));
        assertTrue("Set should contain 'beta'", set.contains("beta"));

        // ------------------------------------------------------------
        // Negative test – request a resource that does not exist.
        // The method is expected to return an empty Set (not null).
        // ------------------------------------------------------------
        Set<String> empty = MetaUtils.loadSetDefinition("/nonexistent_resource_12345.txt");
        assertNotNull("Empty result should be a non‑null Set", empty);
        assertTrue("Result should be empty when resource is missing", empty.isEmpty());
    }
}
