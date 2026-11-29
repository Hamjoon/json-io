package com.cedarsoftware.io;

import com.cedarsoftware.io.MetaUtils;
import com.cedarsoftware.io.JsonIoException;
import org.junit.Test;

import static org.junit.Assert.assertThrows;

/**
 * Tests for {@link MetaUtils#loadSetDefinition(String)} when the supplied
 * resource cannot be found. The current implementation throws a
 * {@link JsonIoException} in this situation, so the test verifies that the
 * exception is indeed thrown.
 */
public class MetaUtils_loadSetDefinition_23_STest {

    @Test
    public void testLoadSetDefinition_missingResourceThrowsException() {
        // Use a resource name that is guaranteed not to exist on the classpath.
        String bogusResource = "this_resource_does_not_exist_1234567890.txt";

        // The method is expected to throw a JsonIoException when the resource cannot be found.
        assertThrows("Expected JsonIoException for missing resource",
                JsonIoException.class,
                () -> MetaUtils.loadSetDefinition(bogusResource));
    }
}
