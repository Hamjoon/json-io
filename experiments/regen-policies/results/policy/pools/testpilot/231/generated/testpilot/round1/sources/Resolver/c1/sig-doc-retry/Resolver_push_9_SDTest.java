package com.cedarsoftware.io;

import com.cedarsoftware.io.Resolver;
import com.cedarsoftware.io.JsonObject;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Deque;

import static org.junit.Assert.*;

public class Resolver_push_9_SDTest {

    @Test
    public void testPush() throws Exception {
        // Arrange: create a concrete Resolver (anonymous subclass) and a JsonObject with some dummy data
        Resolver resolver = new Resolver() {
            @Override
            public Object resolve(JsonObject jsonObject) {
                // No custom resolution needed for this test
                return null;
            }

            @Override
            public Class resolveClass(String className) {
                // No custom class resolution needed for this test
                return null;
            }

            @Override
            public Object resolveObject(JsonObject jsonObject, Class<?> type) {
                // No custom object resolution needed for this test
                return null;
            }
        };

        JsonObject jsonObject = new JsonObject();
        jsonObject.put("name", "test");
        jsonObject.put("value", 123);

        // Act: push the JsonObject onto the resolver's work stack
        resolver.push(jsonObject);

        // Use reflection to access the private workStack field inside Resolver
        Field workStackField = Resolver.class.getDeclaredField("workStack");
        workStackField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Deque<JsonObject> workStack = (Deque<JsonObject>) workStackField.get(resolver);

        // Assert: the work stack should contain exactly one element and it should be the JsonObject we pushed
        assertNotNull("Work stack should not be null", workStack);
        assertEquals("Work stack should contain exactly one element after push", 1, workStack.size());
        assertSame("The top element of the work stack should be the JsonObject that was pushed",
                jsonObject, workStack.peek());

        // Clean up: pop the element to ensure the stack returns to empty state
        JsonObject popped = workStack.pop();
        assertSame("Popped element should be the same JsonObject that was pushed", jsonObject, popped);
        assertTrue("Work stack should be empty after popping the element", workStack.isEmpty());
    }
}
