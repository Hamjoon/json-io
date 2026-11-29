package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import org.mockito.Mockito;

/**
 * Tests the {@link Resolver#getReadOptions()} method.
 */
public class Resolver_getReadOptions_1_SBTest {

    @Test
    public void testGetReadOptions() throws Exception {
        // Arrange – create a Resolver mock that calls real methods (so getReadOptions() works)
        Resolver resolver = Mockito.mock(Resolver.class, Mockito.CALLS_REAL_METHODS);

        // Determine the concrete type of the private 'readOptions' field
        Field readOptionsField = Resolver.class.getDeclaredField("readOptions");
        readOptionsField.setAccessible(true);
        Class<?> readOptionsClass = readOptionsField.getType();

        // Create a mock instance of that type
        Object mockOptions = Mockito.mock(readOptionsClass);

        // Inject the mock into the private field
        readOptionsField.set(resolver, mockOptions);

        // Act – retrieve the read options via the public getter
        Object returnedOptions = resolver.getReadOptions();

        // Assert – the returned object must be the same instance that was injected
        assertSame("Resolver#getReadOptions should return the instance stored in the private field",
                mockOptions, returnedOptions);
    }
}
