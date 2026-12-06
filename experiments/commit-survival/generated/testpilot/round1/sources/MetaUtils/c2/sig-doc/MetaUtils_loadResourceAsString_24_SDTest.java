package com.cedarsoftware.io;

import com.cedarsoftware.io.MetaUtils;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link MetaUtils#loadResourceAsString(String)}.
 *
 * <p>NOTE: This test expects a resource file named
 * {@code com/cedarsoftware/io/testResource.txt} to be available on the test
 * classpath (e.g., under {@code src/test/resources}). The file should contain
 * exactly the text {@code Hello, World!} (without a trailing newline).</p>
 */
public class MetaUtils_loadResourceAsString_24_SDTest {

    @Test
    public void testLoadResourceAsString() {
        // Arrange
        String resourceName = "com/cedarsoftware/io/testResource.txt";
        String expectedContent = "Hello, World!";

        // Act
        String actualContent = MetaUtils.loadResourceAsString(resourceName);

        // Assert
        assertNotNull("The loaded content should not be null", actualContent);
        // Trim to avoid differences in line‑ending handling across platforms
        assertEquals("The content of the resource does not match the expected value",
                     expectedContent, actualContent.trim());

        // Additional sanity check using Hamcrest
        assertThat("Content should contain the word 'World'",
                   actualContent, Matchers.containsString("World"));
    }
}
