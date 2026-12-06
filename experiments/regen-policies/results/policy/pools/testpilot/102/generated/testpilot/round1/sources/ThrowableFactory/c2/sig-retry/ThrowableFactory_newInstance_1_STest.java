package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.Resolver;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link ThrowableFactory#newInstance(Class, JsonObject, Resolver)}.
 */
public class ThrowableFactory_newInstance_1_STest {

    @Test
    public void testNewInstance() throws Exception {
        // Arrange – create a JsonObject that mimics the JSON representation of a Throwable.
        // The json‑io library stores the exception message under the key "detailMessage".
        JsonObject jObj = new JsonObject();
        jObj.put("detailMessage", "Test exception message");

        // Resolver is not needed for this simple case, but we provide a mock to satisfy the signature.
        Resolver resolver = Mockito.mock(Resolver.class);

        // Act – ask the factory to create an instance of java.lang.Exception.
        ThrowableFactory factory = new ThrowableFactory();
        Object result = factory.newInstance(Exception.class, jObj, resolver);

        // Assert – the result should be an Exception with the expected message.
        assertTrue("Result should be an instance of Exception", result instanceof Exception);
        Exception ex = (Exception) result;
        assertEquals("Message should be taken from the JsonObject",
                     "Test exception message", ex.getMessage());

        // Additional sanity checks – ensure no cause is set when none is supplied.
        assertNull("Cause should be null when not provided", ex.getCause());
    }
}
