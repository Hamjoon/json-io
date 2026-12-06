package com.cedarsoftware.io;

import com.cedarsoftware.io.MetaUtils;
import com.cedarsoftware.io.JsonIoException;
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

        // Negative case: request a resource that does not exist and verify that a
        // JsonIoException (the behaviour of MetaUtils.loadResourceAsString) is thrown.
        try {
            MetaUtils.loadResourceAsString("this_resource_does_not_exist_12345.txt");
            fail("Expected JsonIoException for a missing resource");
        } catch (JsonIoException expected) {
            // expected path – the exception message typically contains the missing resource name
            assertTrue("Exception message should mention the missing resource name",
                    expected.getMessage().contains("this_resource_does_not_exist_12345.txt"));
        }
    }
}
