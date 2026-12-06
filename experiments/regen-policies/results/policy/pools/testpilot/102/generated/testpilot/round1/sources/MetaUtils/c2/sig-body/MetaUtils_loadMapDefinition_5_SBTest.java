package com.cedarsoftware.io;

import com.cedarsoftware.io.MetaUtils;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class MetaUtils_loadMapDefinition_5_SBTest {

    @Test
    public void testLoadMapDefinition() {
        String bogusResource = "nonexistent_resource_12345.txt";

        try {
            MetaUtils.loadMapDefinition(bogusResource);
            fail("Expected IllegalArgumentException to be thrown for missing resource");
        } catch (IllegalArgumentException e) {
            // Verify that the exception message mentions the missing resource name
            assertThat(e.getMessage(), Matchers.containsString(bogusResource));
            // Verify that the message contains the expected hint about the resources folder
            assertThat(e.getMessage(), Matchers.containsString("resources folder"));
        }
    }
}
