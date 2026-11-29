package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link Resolver#getReadOptions()}.
 */
public class Resolver_getReadOptions_1_STest {

    @Test
    public void testGetReadOptions() {
        // Arrange: create an Options instance and a mock JsonReader that returns it.
        JsonReader.Options expectedOptions = new JsonReader.Options();
        JsonReader mockReader = Mockito.mock(JsonReader.class);
        Mockito.when(mockReader.getReadOptions()).thenReturn(expectedOptions);

        // Act: create a concrete Resolver (Resolver is abstract) and retrieve the options.
        Resolver resolver = new Resolver(mockReader) {
            // No additional behaviour required for this test.
        };
        JsonReader.Options actualOptions = resolver.getReadOptions();

        // Assert: the Resolver should return the same Options instance supplied by the JsonReader.
        assertSame("Resolver should return the Options provided by JsonReader",
                expectedOptions, actualOptions);
    }
}
