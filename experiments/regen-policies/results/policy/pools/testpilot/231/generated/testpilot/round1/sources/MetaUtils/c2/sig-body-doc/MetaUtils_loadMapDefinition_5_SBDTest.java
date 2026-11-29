package com.cedarsoftware.io;

import com.cedarsoftware.io.MetaUtils;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class MetaUtils_loadMapDefinition_5_SBDTest {

    @Test
    public void testLoadMapDefinition() {
        // Arrange: a resource name that does not exist on the classpath
        String missingResource = "nonexistent_resource_12345.properties";

        // Act & Assert: the method should throw an IllegalArgumentException with a helpful message
        try {
            MetaUtils.loadMapDefinition(missingResource);
            fail("Expected IllegalArgumentException to be thrown for missing resource");
        } catch (IllegalArgumentException e) {
            // Verify that the exception message contains the expected text
            assertThat(e.getMessage(),
                    Matchers.allOf(
                            Matchers.containsString("Error reading in"),
                            Matchers.containsString(missingResource)
                    ));
        }
    }
}
