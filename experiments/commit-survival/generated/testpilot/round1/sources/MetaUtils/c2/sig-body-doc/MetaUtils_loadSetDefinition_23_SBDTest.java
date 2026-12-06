package com.cedarsoftware.io;

import com.cedarsoftware.io.MetaUtils;
import com.cedarsoftware.io.JsonIoException;
import org.junit.Test;
import static org.junit.Assert.fail;
import static org.hamcrest.MatcherAssert.assertThat;
import org.hamcrest.Matchers;

/**
 * Tests for {@link MetaUtils#loadSetDefinition(String)}.
 */
public class MetaUtils_loadSetDefinition_23_SBDTest {

    @Test
    public void testLoadSetDefinition() {
        // Use a resource name that is guaranteed not to exist.
        String missingResource = "nonexistent_resource_12345.txt";

        try {
            MetaUtils.loadSetDefinition(missingResource);
            fail("Expected JsonIoException to be thrown for missing resource");
        } catch (JsonIoException e) {
            // Verify that the exception message mentions the missing resource name.
            assertThat(e.getMessage(), Matchers.containsString(missingResource));
        }
    }
}
