package com.cedarsoftware.io;

import com.cedarsoftware.io.MetaUtils;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class MetaUtils_loadSetDefinition_6_SDTest {

    @Test
    public void testLoadSetDefinition() {
        try {
            // Attempt to load a resource that does not exist.
            MetaUtils.loadSetDefinition("nonexistent_resource.txt");
            fail("Expected IllegalArgumentException when the resource cannot be found");
        } catch (IllegalArgumentException e) {
            // Verify that the exception message mentions the missing resource name.
            assertThat(e.getMessage(), Matchers.containsString("nonexistent_resource.txt"));
        }
    }
}
