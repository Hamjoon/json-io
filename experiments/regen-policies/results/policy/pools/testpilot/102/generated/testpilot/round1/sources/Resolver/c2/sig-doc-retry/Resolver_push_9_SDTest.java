package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Deque;

import static org.junit.Assert.*;

public class Resolver_push_9_SDTest {

    @Test
    public void testPush() throws Exception {
        // Arrange: create a mock Resolver that calls real methods for concrete implementations
        Resolver resolver = Mockito.mock(Resolver.class, Mockito.CALLS_REAL_METHODS);
        JsonObject mockJsonObject = Mockito.mock(JsonObject.class);

        // Act: push the mock JsonObject onto the resolver
        resolver.push(mockJsonObject);

        // Assert: the internal stack of the resolver now contains the pushed object.
        // The stack field is private, so we access it via reflection.
        Field stackField = Resolver.class.getDeclaredField("stack");
        stackField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Deque<JsonObject> stack = (Deque<JsonObject>) stackField.get(resolver);

        assertNotNull("Resolver stack should not be null after push", stack);
        assertEquals("Resolver stack should contain exactly one element after push", 1, stack.size());
        assertSame("The object on the stack should be the same instance that was pushed",
                mockJsonObject, stack.peek());
    }
}
