package com.cedarsoftware.io;

import com.cedarsoftware.io.Resolver;
import com.cedarsoftware.io.JsonReader;
import org.junit.Test;
import static org.junit.Assert.assertSame;
import org.mockito.Mockito;

/**
 * Tests for {@link Resolver#getReadOptions()}.
 */
public class Resolver_getReadOptions_1_STest {

    @Test
    public void testGetReadOptions() {
        // Arrange: create a mock ReadOptions and a mock JsonReader that returns it.
        JsonReader.ReadOptions mockOptions = Mockito.mock(JsonReader.ReadOptions.class);
        JsonReader mockReader = Mockito.mock(JsonReader.class);
        Mockito.when(mockReader.getReadOptions()).thenReturn(mockOptions);

        // Act: construct the Resolver with the mocked JsonReader.
        Resolver resolver = new Resolver(mockReader);

        // Assert: the Resolver should return the same ReadOptions instance it received.
        assertSame("Resolver should return the ReadOptions supplied by JsonReader",
                mockOptions, resolver.getReadOptions());
    }
}
