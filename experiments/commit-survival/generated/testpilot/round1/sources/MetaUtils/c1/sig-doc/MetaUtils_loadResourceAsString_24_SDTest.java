package com.cedarsoftware.io;

import com.cedarsoftware.io.MetaUtils;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link MetaUtils#loadResourceAsString(String)}.
 */
public class MetaUtils_loadResourceAsString_24_SDTest {

    @Test
    public void testLoadResourceAsString() {
        // --- Positive case: load a known resource that is guaranteed to be on the classpath.
        // The compiled MetaUtils class file is always present in the same JAR/module.
        String classResource = "com/cedarsoftware/io/MetaUtils.class";
        String result = MetaUtils.loadResourceAsString(classResource);
        assertNotNull("Result should not be null for an existing resource", result);
        // The class file is binary; when interpreted as a UTF‑8 string it will contain at least some characters.
        // We assert that the length is greater than zero.
        assertThat("Resulting string should have positive length", result.length(), Matchers.greaterThan(0));

        // --- Negative case: request a resource that does not exist.
        String missingResource = "nonexistent_resource_12345.txt";
        String missingResult = MetaUtils.loadResourceAsString(missingResource);
        // The contract of loadResourceAsString is to return null when the resource cannot be found.
        assertNull("Result should be null for a missing resource", missingResult);
    }
}
