package com.cedarsoftware.io;

import com.cedarsoftware.io.MetaUtils;
import org.junit.Test;
import static org.junit.Assert.*;

public class MetaUtils_loadResourceAsString_24_SBDTest {

    @Test
    public void testLoadResourceAsString() {
        // Positive case: load a well‑known text resource that is always present on the classpath.
        // The JAR manifest is a plain‑text file that contains the line "Manifest-Version".
        String manifest = MetaUtils.loadResourceAsString("META-INF/MANIFEST.MF");
        assertNotNull("The manifest content should not be null", manifest);
        assertTrue("The manifest should contain the standard header",
                manifest.contains("Manifest-Version"));

        // Negative case: request a resource that does not exist and verify that an
        // IllegalArgumentException (the behaviour of MetaUtils.loadResourceAsBytes) is thrown.
        try {
            MetaUtils.loadResourceAsString("this_resource_does_not_exist_12345.txt");
            fail("Expected IllegalArgumentException for a missing resource");
        } catch (IllegalArgumentException expected) {
            // expected path – the exception message typically contains the missing resource name
            assertTrue("Exception message should mention the missing resource name",
                    expected.getMessage().contains("this_resource_does_not_exist_12345.txt"));
        }
    }
}
