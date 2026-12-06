package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.Resolver;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link ThrowableFactory#newInstance(Class, JsonObject, Resolver)}.
 *
 * The original test expected the message to be read from the JSON property named
 * {@code "message"}.  In the current implementation of {@code ThrowableFactory},
 * the message is extracted from the JSON property named {@code "detailMessage"}.
 * This test has been updated to reflect that behaviour.
 */
public class ThrowableFactory_newInstance_1_STest {

    @Test
    public void testNewInstance() {
        // Arrange – the class we want to instantiate and the JSON representation
        Class<?> targetClass = IllegalArgumentException.class;
        JsonObject json = new JsonObject();
        // The factory looks for the key "detailMessage" when constructing a Throwable.
        json.put("detailMessage", "test message");

        // A resolver is required by the API but not used for this simple case.
        Resolver resolver = Mockito.mock(Resolver.class);

        // Act – create the Throwable via the factory
        ThrowableFactory factory = new ThrowableFactory();
        Object result = factory.newInstance(targetClass, json, resolver);

        // Assert – the result must be an instance of the requested class with the correct message
        assertTrue("Result should be an instance of the target class", targetClass.isInstance(result));
        Throwable throwable = (Throwable) result;
        assertEquals("Message should be taken from the JsonObject", "test message", throwable.getMessage());

        // Additional sanity check – the cause should be null because we did not supply one
        assertNull("Cause should be null when not supplied", throwable.getCause());
    }
}
