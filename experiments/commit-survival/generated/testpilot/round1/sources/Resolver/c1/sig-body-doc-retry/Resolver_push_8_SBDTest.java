package com.cedarsoftware.io;

import com.cedarsoftware.io.Resolver;
import com.cedarsoftware.io.JsonObject;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Deque;

import static org.junit.Assert.*;

public class Resolver_push_8_SBDTest {

    @Test
    public void testPush() throws Exception {
        // Arrange: create a concrete Resolver (anonymous subclass) and a JsonObject with some dummy data
        Resolver resolver = new Resolver() {
            @Override
            public Object resolve(Object root, JsonObject json) {
                // Minimal implementation for the abstract method – not used in this test
                return null;
            }
        };
        JsonObject json = new JsonObject();
        json.put("sampleKey", "sampleValue");

        // Act: push the JsonObject onto the resolver's internal stack
        resolver.push(json);

        // Assert: use reflection to inspect the private stack field
        Field stackField = Resolver.class.getDeclaredField("stack");
        stackField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Deque<JsonObject> stack = (Deque<JsonObject>) stackField.get(resolver);

        // The stack should contain exactly one element, which is the JsonObject we pushed
        assertEquals("Stack should contain exactly one element after push", 1, stack.size());
        assertSame("The element on the stack should be the same JsonObject that was pushed", json, stack.peek());
    }
}
