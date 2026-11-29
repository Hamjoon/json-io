package com.cedarsoftware.io;

import com.cedarsoftware.io.Resolver;
import com.cedarsoftware.io.JsonReader;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class Resolver_getReadOptions_1_SBTest {

    @Test
    public void testGetReadOptions() {
        // Arrange: create a mock ReadOptions and a mock JsonReader that returns it
        JsonReader.ReadOptions mockOptions = Mockito.mock(JsonReader.ReadOptions.class);
        JsonReader mockReader = Mockito.mock(JsonReader.class);
        Mockito.when(mockReader.getReadOptions()).thenReturn(mockOptions);

        // Act: construct the Resolver with the mocked JsonReader
        Resolver resolver = new Resolver(mockReader);

        // Assert: getReadOptions should return the same instance supplied by JsonReader
        assertSame("Resolver should return the ReadOptions provided by JsonReader",
                mockOptions, resolver.getReadOptions());
    }
}
