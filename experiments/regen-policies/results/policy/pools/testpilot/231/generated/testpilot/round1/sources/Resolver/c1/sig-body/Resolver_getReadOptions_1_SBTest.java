package com.cedarsoftware.io;

import com.cedarsoftware.io.Resolver;
import com.cedarsoftware.io.JsonReader;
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
        // Arrange – create a Resolver instance (the JsonReader argument is not used for this test)
        Resolver resolver = new Resolver(null);

        // Create a mock ReadOptions instance (the concrete type is JsonReader.ReadOptions)
        JsonReader.ReadOptions mockOptions = Mockito.mock(JsonReader.ReadOptions.class);

        // Use reflection to inject the mock into the private 'readOptions' field of Resolver
        Field readOptionsField = Resolver.class.getDeclaredField("readOptions");
        readOptionsField.setAccessible(true);
        readOptionsField.set(resolver, mockOptions);

        // Act – retrieve the read options via the public getter
        JsonReader.ReadOptions returnedOptions = resolver.getReadOptions();

        // Assert – the returned object must be the same instance that was injected
        assertSame("Resolver#getReadOptions should return the instance stored in the private field",
                mockOptions, returnedOptions);
    }
}
