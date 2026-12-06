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
        // Arrange: create a concrete Resolver (anonymous subclass) and a JsonObject to push
        Resolver resolver = new Resolver() {
            @Override
            public void addReference(Object obj) {
                // No‑op for this test
            }

            @Override
            public Object resolve(JsonObject obj) {
                // No‑op for this test
                return null;
            }

            @Override
            public void setReference(Object obj, JsonObject jsonObject) {
                // No‑op for this test
            }
        };
        JsonObject jsonObject = new JsonObject();

        // Use reflection to obtain the private 'stack' field from Resolver
        Field stackField = Resolver.class.getDeclaredField("stack");
        stackField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Deque<JsonObject> stack = (Deque<JsonObject>) stackField.get(resolver);

        int sizeBefore = stack.size();

        // Act: push the JsonObject onto the Resolver
        resolver.push(jsonObject);

        // Assert: the stack size increased by one and the top element is the pushed object
        assertEquals("Stack size should increase by one after push", sizeBefore + 1, stack.size());
        assertSame("Top of the stack should be the JsonObject that was pushed", jsonObject, stack.peek());
    }
}
