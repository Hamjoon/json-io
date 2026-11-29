package com.cedarsoftware.io;

import com.cedarsoftware.io.MetaUtils;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import java.util.Set;

/**
 * Tests for {@link MetaUtils#loadSetDefinition(String)}.
 */
public class MetaUtils_loadSetDefinition_23_STest {

    @Test
    public void testLoadSetDefinition() throws Exception {
        // Preserve the original context class loader so we can restore it after the test.
        ClassLoader original = Thread.currentThread().getContextClassLoader();

        // Prepare a mock class loader that will return a known InputStream for the requested resource name.
        ClassLoader mockLoader = Mockito.mock(ClassLoader.class);
        String resourceName = "testSetDefinition.txt";

        // The resource file is expected to contain one entry per line.
        // Using line breaks ensures that MetaUtils.loadSetDefinition reads three distinct entries.
        String resourceContent = "alpha\nbeta\nalpha\ngamma";
        ByteArrayInputStream bais = new ByteArrayInputStream(resourceContent.getBytes(StandardCharsets.UTF_8));

        // When the mock loader is asked for this resource, give it the prepared stream.
        Mockito.when(mockLoader.getResourceAsStream(resourceName)).thenReturn(bais);

        try {
            // Install the mock loader as the thread context class loader.
            Thread.currentThread().setContextClassLoader(mockLoader);

            // Call the method under test.
            Set<String> result = MetaUtils.loadSetDefinition(resourceName);

            // Verify that the set contains the expected distinct elements.
            assertNotNull("Resulting set should not be null", result);
            assertEquals("Set should contain exactly three distinct entries", 3, result.size());
            assertTrue("Set should contain 'alpha'", result.contains("alpha"));
            assertTrue("Set should contain 'beta'", result.contains("beta"));
            assertTrue("Set should contain 'gamma'", result.contains("gamma"));
        } finally {
            // Restore the original class loader to avoid side‑effects on other tests.
            Thread.currentThread().setContextClassLoader(original);
        }
    }
}
