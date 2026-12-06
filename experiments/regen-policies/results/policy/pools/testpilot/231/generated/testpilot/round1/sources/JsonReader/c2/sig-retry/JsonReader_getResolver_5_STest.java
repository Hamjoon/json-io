package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.lang.reflect.Method;

/**
 * Tests for {@link JsonReader#getResolver()}.
 */
public class JsonReader_getResolver_5_STest {

    @Test
    public void testGetResolver() throws Exception {
        // JsonReader no longer has a String‑based constructor.
        // Use the ReadOptions constructor (the default options contain no resolver).
        ReadOptions options = new ReadOptions();
        JsonReader reader = new JsonReader(options);

        // By default no resolver should be configured.
        assertNull("Resolver should be null before it is set", reader.getResolver());

        // Resolve the (package‑private) Resolver interface via reflection.
        Class<?> resolverClass = Class.forName("com.cedarsoftware.io.JsonReader$Resolver");

        // Create a mock of the resolver interface.
        Object mockResolver = Mockito.mock(resolverClass);

        // Invoke the setter reflectively (its signature uses the Resolver type).
        Method setResolver = JsonReader.class.getMethod("setResolver", resolverClass);
        setResolver.invoke(reader, mockResolver);

        // The getter must return the exact instance that was set.
        Object returnedResolver = reader.getResolver();
        assertSame("Getter must return the resolver that was set", mockResolver, returnedResolver);
    }
}
