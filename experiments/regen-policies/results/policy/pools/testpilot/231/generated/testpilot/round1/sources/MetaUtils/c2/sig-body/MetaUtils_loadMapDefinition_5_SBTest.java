package com.cedarsoftware.io;

import com.cedarsoftware.io.MetaUtils;
import org.junit.Test;
import static org.junit.Assert.*;

public class MetaUtils_loadMapDefinition_5_SBTest {

    @Test
    public void testLoadMapDefinition() {
        String bogusResource = "nonexistent/resource/does_not_exist.txt";
        try {
            MetaUtils.loadMapDefinition(bogusResource);
            fail("Expected IllegalArgumentException to be thrown for missing resource");
        } catch (IllegalArgumentException e) {
            // Verify that the exception message mentions the resource name
            assertTrue("Exception message should contain the resource name",
                    e.getMessage().contains(bogusResource));
        }
    }
}
