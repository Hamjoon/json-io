package com.cedarsoftware.io;

import com.cedarsoftware.io.Resolver;
import com.cedarsoftware.io.JsonObject;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Deque;

import static org.junit.Assert.*;

public class Resolver_push_9_SBDTest {

    @Test
    public void testPush() throws Exception {
        // Arrange: create a Resolver and a JsonObject to push
        Resolver resolver = new Resolver();
        JsonObject jsonObject = new JsonObject();

        // Use reflection to access the private 'stack' field inside Resolver
        Field stackField = Resolver.class.getDeclaredField("stack");
        stackField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Deque<JsonObject> stack = (Deque<JsonObject>) stackField.get(resolver);

        // Capture the initial size of the stack
        int initialSize = stack.size();

        // Act: push the JsonObject onto the Resolver's stack
        resolver.push(jsonObject);

        // Assert: the stack size increased by one and the top element is the pushed object
        assertEquals("Stack size should increase by one after push", initialSize + 1, stack.size());
        assertSame("Top of the stack should be the JsonObject that was pushed", jsonObject, stack.peek());
    }
}
