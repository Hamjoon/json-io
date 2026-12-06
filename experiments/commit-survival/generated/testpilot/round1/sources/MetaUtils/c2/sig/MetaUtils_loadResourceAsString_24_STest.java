package com.cedarsoftware.io;

import com.cedarsoftware.io.MetaUtils;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link MetaUtils#loadResourceAsString(String)}.
 */
public class MetaUtils_loadResourceAsString_24_STest {

    @Test
    public void testLoadResourceAsString() {
        // Use the compiled .class file of this test class as a known resource.
        // The resource name must be in the form "package/path/ClassName.class".
        String resourceName = this.getClass().getName().replace('.', '/') + ".class";

        // Load the resource as a String using the method under test.
        String result = MetaUtils.loadResourceAsString(resourceName);

        // Verify that the result is not null and contains the class name,
        // which should be present somewhere in the binary .class content when interpreted as a String.
        assertNotNull("The loaded resource string should not be null", result);
        assertThat("The loaded string should contain the class name",
                result, Matchers.containsString("MetaUtils_loadResourceAsString_24_STest"));
        // Additionally, ensure that some content was actually read.
        assertTrue("The loaded string should have a non‑zero length", result.length() > 0);
    }
}
