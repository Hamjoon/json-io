package com.cedarsoftware.io;

import com.cedarsoftware.io.Resolver;
import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.util.Deque;
import org.mockito.Mockito;

public class Resolver_push_9_STest {

    @Test
    public void testPush() throws Exception {
        // Arrange: create a Resolver mock that calls real methods for concrete implementations
        Resolver resolver = Mockito.mock(Resolver.class, Mockito.CALLS_REAL_METHODS);
        JsonObject json = Mockito.mock(JsonObject.class);

        // Use reflection to obtain the private stack that Resolver maintains
        Field stackField = Resolver.class.getDeclaredField("stack");
        stackField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Deque<JsonObject> stack = (Deque<JsonObject>) stackField.get(resolver);

        // Verify the stack is initially empty
        assertTrue("Stack should be empty before push", stack.isEmpty());

        // Act: push the JsonObject onto the resolver
        resolver.push(json);

        // Assert: the stack now contains exactly the pushed object
        assertEquals("Stack size should be 1 after push", 1, stack.size());
        assertSame("Top of the stack should be the pushed JsonObject", json, stack.peek());
    }
}
