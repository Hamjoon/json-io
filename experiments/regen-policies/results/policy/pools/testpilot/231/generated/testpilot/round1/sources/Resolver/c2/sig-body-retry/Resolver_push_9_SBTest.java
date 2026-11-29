package com.cedarsoftware.io;

import com.cedarsoftware.io.ResolverImpl;
import com.cedarsoftware.io.JsonObject;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Deque;

import static org.junit.Assert.*;

public class Resolver_push_9_SBTest {

    @Test
    public void testPush() throws Exception {
        // Arrange: create a concrete Resolver implementation and a JsonObject to push
        Resolver resolver = new ResolverImpl();
        JsonObject jsonObject = new JsonObject();

        // Act: push the JsonObject onto the resolver's internal stack
        resolver.push(jsonObject);

        // Assert: use reflection to inspect the private 'stack' field
        Field stackField = Resolver.class.getDeclaredField("stack");
        stackField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Deque<JsonObject> stack = (Deque<JsonObject>) stackField.get(resolver);

        assertNotNull("Internal stack should not be null", stack);
        assertFalse("Stack should not be empty after push", stack.isEmpty());
        assertEquals("Stack size should be 1 after a single push", 1, stack.size());
        assertSame("The object on top of the stack should be the one that was pushed",
                jsonObject, stack.peek());
    }
}
