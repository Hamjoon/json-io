package com.cedarsoftware.io;

import com.cedarsoftware.io.MetaUtils;
import com.cedarsoftware.util.io.JsonIoException;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class MetaUtils_loadMapDefinition_22_SBTest {

    @Test
    public void testLoadMapDefinition_missingResource() {
        String missingResource = "nonexistent_resource_12345.properties";
        try {
            MetaUtils.loadMapDefinition(missingResource);
            fail("Expected JsonIoException to be thrown for missing resource");
        } catch (JsonIoException e) {
            // Verify that the exception message mentions the missing resource name
            assertThat(e.getMessage(), Matchers.containsString(missingResource));
        }
    }
}
