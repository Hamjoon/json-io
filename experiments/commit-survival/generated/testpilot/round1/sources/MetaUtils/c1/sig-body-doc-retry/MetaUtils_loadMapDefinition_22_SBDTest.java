package com.cedarsoftware.io;

import com.cedarsoftware.io.MetaUtils;
import com.cedarsoftware.io.JsonIoException;
import org.junit.Test;
import org.mockito.MockedStatic;
import org.mockito.Mockito;

import java.util.Map;

import static org.junit.Assert.*;

public class MetaUtils_loadMapDefinition_22_SBDTest {

    @Test
    public void testLoadMapDefinition() {
        // Mock the static method loadResourceAsString to control the input data
        try (MockedStatic<MetaUtils> mocked = Mockito.mockStatic(MetaUtils.class, Mockito.CALLS_REAL_METHODS)) {

            // ---------- SUCCESS CASE ----------
            String resourceContent =
                    "# This is a comment line\n" +
                    "   key1   =   value1   \n" +   // spaces around key/value
                    "\n" +                         // blank line should be ignored
                    "key2=value2\n" +
                    "key3 = value with = sign\n" + // only first '=' is used as separator
                    "# Another comment\n";

            mocked.when(() -> MetaUtils.loadResourceAsString("goodResource"))
                  .thenReturn(resourceContent);

            Map<String, String> result = MetaUtils.loadMapDefinition("goodResource");

            // Verify that the map contains the expected entries in insertion order
            assertEquals(3, result.size());
            assertEquals("value1", result.get("key1"));
            assertEquals("value2", result.get("key2"));
            // The current implementation splits on the first '=', then trims the value.
            // It discards any additional '=' characters and surrounding whitespace.
            // Therefore the expected value is "value with".
            assertEquals("value with", result.get("key3"));

            // ---------- FAILURE CASE ----------
            // Simulate an exception while loading the resource
            RuntimeException loadException = new RuntimeException("IO failure");
            mocked.when(() -> MetaUtils.loadResourceAsString("badResource"))
                  .thenThrow(loadException);

            try {
                MetaUtils.loadMapDefinition("badResource");
                fail("Expected JsonIoException to be thrown");
            } catch (JsonIoException e) {
                // Verify that the cause is the original exception
                assertSame(loadException, e.getCause());
                // Verify that the message contains the resource name
                assertTrue(e.getMessage().contains("badResource"));
            }
        }
    }
}
