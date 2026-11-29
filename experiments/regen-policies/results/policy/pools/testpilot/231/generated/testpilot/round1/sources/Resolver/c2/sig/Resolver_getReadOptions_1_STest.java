package com.cedarsoftware.io;

import com.cedarsoftware.io.Resolver;
import com.cedarsoftware.io.JsonReader;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link Resolver#getReadOptions()}.
 */
public class Resolver_getReadOptions_1_STest {

    @Test
    public void testGetReadOptions() {
        // Arrange: create a ReadOptions instance and a mock JsonReader that returns it.
        JsonReader.ReadOptions expectedOptions = new JsonReader.ReadOptions();
        JsonReader mockReader = Mockito.mock(JsonReader.class);
        Mockito.when(mockReader.getReadOptions()).thenReturn(expectedOptions);

        // Act: create the Resolver with the mocked JsonReader and retrieve the options.
        Resolver resolver = new Resolver(mockReader);
        JsonReader.ReadOptions actualOptions = resolver.getReadOptions();

        // Assert: the Resolver should return the same ReadOptions instance supplied by the JsonReader.
        assertSame("Resolver should return the ReadOptions provided by JsonReader", expectedOptions, actualOptions);
    }
}
