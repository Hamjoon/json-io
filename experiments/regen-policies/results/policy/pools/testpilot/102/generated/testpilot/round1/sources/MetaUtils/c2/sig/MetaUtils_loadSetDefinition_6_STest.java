package com.cedarsoftware.io;

import com.cedarsoftware.io.MetaUtils;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Tests for {@link MetaUtils#loadSetDefinition(String)}.
 *
 * The implementation of {@code loadSetDefinition} attempts to locate the supplied
 * resource name via {@code MetaUtils.class.getResourceAsStream}.  When the resource
 * cannot be found the method throws an {@link IllegalArgumentException}.
 *
 * This test verifies that behaviour by supplying a resource name that is guaranteed
 * not to exist on the class‑path.
 */
public class MetaUtils_loadSetDefinition_6_STest {

    @Test(expected = IllegalArgumentException.class)
    public void testLoadSetDefinition() {
        // The resource name does not exist; the method should throw IllegalArgumentException.
        MetaUtils.loadSetDefinition("this_resource_does_not_exist_12345.txt");
    }
}
