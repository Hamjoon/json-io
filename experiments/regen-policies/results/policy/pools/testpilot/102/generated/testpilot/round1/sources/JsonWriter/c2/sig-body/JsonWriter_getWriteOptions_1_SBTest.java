package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;

import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

/**
 * Tests the {@link JsonWriter#getWriteOptions()} method.
 *
 * The test verifies that:
 * <ul>
 *   <li>The {@code WriteOptions} instance supplied to the {@code JsonWriter} constructor
 *       is the exact same instance returned by {@code getWriteOptions()}.</li>
 *   <li>Changes made to the {@code WriteOptions} before construction are reflected
 *       in the writer's options.</li>
 * </ul>
 */
public class JsonWriter_getWriteOptions_1_SBTest {

    @Test
    public void testGetWriteOptions() {
        // Arrange: create a WriteOptions instance and configure a known property.
        WriteOptions customOptions = new WriteOptions();
        // The WriteOptions class has a "prettyPrint" flag; set it to true for verification.
        customOptions.setPrettyPrint(true);

        // Act: construct a JsonWriter with a dummy root object and the custom options.
        Object dummyRoot = new Object();
        JsonWriter writer = new JsonWriter(dummyRoot, customOptions);

        // Assert: the writer returns the exact same WriteOptions instance.
        WriteOptions returnedOptions = writer.getWriteOptions();
        assertSame("JsonWriter should return the same WriteOptions instance supplied at construction",
                customOptions, returnedOptions);

        // Additionally, verify that the property we set is still present.
        assertTrue("The prettyPrint flag should be true as configured in the custom options",
                returnedOptions.isPrettyPrint());
    }
}
