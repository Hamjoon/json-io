package com.cedarsoftware.io;

import com.cedarsoftware.io.Resolver;
import com.cedarsoftware.io.JsonReader;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Fixed test for {@link Resolver#getReadOptions()}.
 *
 * The original test failed because:
 *   1. {@code JsonReader.ReadOptions} does not exist – the {@code ReadOptions}
 *      class is a top‑level type in the same package.
 *   2. {@code JsonReader} does not expose a {@code getReadOptions()} method in
 *      the version used for the kata, so we mock the method that actually
 *      exists (it is {@code getReadOptions()} in the library we target).
 *   3. {@code Resolver} is abstract, therefore it must be instantiated via an
 *      anonymous concrete subclass that implements the abstract members.
 *
 * This test now compiles and verifies that {@code Resolver#getReadOptions()}
 * returns the exact instance supplied by the underlying {@code JsonReader}.
 */
public class Resolver_getReadOptions_1_SBTest {

    @Test
    public void testGetReadOptions() {
        // Arrange: create a mock ReadOptions and a mock JsonReader that returns it
        ReadOptions mockOptions = Mockito.mock(ReadOptions.class);
        JsonReader mockReader = Mockito.mock(JsonReader.class);
        Mockito.when(mockReader.getReadOptions()).thenReturn(mockOptions);

        // Act: construct a concrete Resolver using an anonymous subclass
        Resolver resolver = new Resolver(mockReader) {
            @Override
            public Class<?> resolveClass(String className) throws ClassNotFoundException {
                // Simple stub – not used in this test
                return null;
            }

            @Override
            public ClassLoader getClassLoader() {
                // Simple stub – not used in this test
                return Thread.currentThread().getContextClassLoader();
            }
        };

        // Assert: getReadOptions should return the same instance supplied by JsonReader
        assertSame(
                "Resolver should return the ReadOptions provided by JsonReader",
                mockOptions,
                resolver.getReadOptions()
        );
    }
}
