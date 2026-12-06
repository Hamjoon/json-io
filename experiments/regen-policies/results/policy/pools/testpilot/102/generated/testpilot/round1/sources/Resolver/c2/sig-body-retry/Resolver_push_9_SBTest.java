package com.cedarsoftware.io;

import com.cedarsoftware.io.Resolver;
import com.cedarsoftware.io.JsonObject;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Deque;

import static org.junit.Assert.*;

public class Resolver_push_9_SBTest {

    @Test
    public void testPush() throws Exception {
        // Arrange: create a concrete Resolver (via anonymous subclass) and a JsonObject to push
        Resolver resolver = new Resolver() {
            @Override
            public void addReference(String id, Object obj) {
                // No‑op for this test
            }

            @Override
            public Object resolveReference(String id) {
                // No‑op for this test
                return null;
            }
        };
        JsonObject jsonObject = new JsonObject();

        // Act: push the JsonObject onto the resolver's internal stack
        resolver.push(jsonObject);

        // Assert: using reflection, verify that the internal stack now contains the object
        Field stackField = Resolver.class.getDeclaredField("stack");
        stackField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Deque<JsonObject> stack = (Deque<JsonObject>) stackField.get(resolver);

        assertNotNull("Internal stack should not be null", stack);
        assertEquals("Stack size should be 1 after a single push", 1, stack.size());
        assertSame("The object on top of the stack should be the one that was pushed",
                jsonObject, stack.peek());
    }
}
