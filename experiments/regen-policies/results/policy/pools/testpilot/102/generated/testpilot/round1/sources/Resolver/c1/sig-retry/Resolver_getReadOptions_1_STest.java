package com.cedarsoftware.io;

import com.cedarsoftware.io.Resolver;
import com.cedarsoftware.io.JsonReader;
import com.cedarsoftware.io.ReadOptions;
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
        ReadOptions mockOptions = Mockito.mock(ReadOptions.class);
        JsonReader mockReader = Mockito.mock(JsonReader.class);
        Mockito.when(mockReader.getReadOptions()).thenReturn(mockOptions);

        // Act: construct a concrete Resolver with the mocked JsonReader.
        // Resolver is abstract, so we provide an anonymous subclass that implements
        // the required abstract methods with simple stubs.
        Resolver resolver = new Resolver(mockReader) {
            @Override
            public Class<?> resolveClass(String className) {
                return null; // stub implementation for the test
            }

            @Override
            public Object resolveObject(Object obj) {
                return obj; // stub implementation for the test
            }

            // The JsonWriterResolver side of the contract (if any) can also be stubbed.
            @Override
            public Class<?> resolveClass(Class<?> clazz) {
                return clazz; // stub implementation for the test
            }

            @Override
            public Object resolveObject(Object obj, Class<?> clazz) {
                return obj; // stub implementation for the test
            }
        };

        // Assert: the Resolver should return the same ReadOptions instance it received.
        assertSame(
                "Resolver should return the ReadOptions supplied by JsonReader",
                mockOptions,
                resolver.getReadOptions()
        );
    }
}
