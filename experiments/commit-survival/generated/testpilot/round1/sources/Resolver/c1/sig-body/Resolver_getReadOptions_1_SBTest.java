package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonReader;
import com.cedarsoftware.io.Resolver;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link Resolver#getReadOptions()}.
 */
public class Resolver_getReadOptions_1_SBTest {

    @Test
    public void testGetReadOptions() {
        // Arrange: create a mock JsonReader that returns a mock ReadOptions instance
        JsonReader mockReader = Mockito.mock(JsonReader.class);
        JsonReader.ReadOptions mockReadOptions = Mockito.mock(JsonReader.ReadOptions.class);
        Mockito.when(mockReader.getReadOptions()).thenReturn(mockReadOptions);

        // Act: construct the Resolver with the mocked JsonReader
        Resolver resolver = new Resolver(mockReader);

        // Assert: the ReadOptions returned by the resolver is the same instance supplied by the JsonReader
        assertSame("Resolver should return the ReadOptions supplied by JsonReader",
                mockReadOptions, resolver.getReadOptions());
    }
}
