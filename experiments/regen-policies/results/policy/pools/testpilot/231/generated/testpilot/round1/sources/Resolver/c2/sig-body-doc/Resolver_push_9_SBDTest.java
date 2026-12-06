package com.cedarsoftware.io;

import com.cedarsoftware.io.Resolver;
import com.cedarsoftware.io.reflect.Injector;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.util.Deque;

/**
 * Tests for {@link Resolver#push(JsonObject)}.
 */
public class Resolver_push_9_SBDTest {

    @Test
    public void testPush() throws Exception {
        // Arrange: create a Resolver and a JsonObject with a simple field.
        Resolver resolver = new Resolver();
        JsonObject jsonObject = new JsonObject();
        jsonObject.put("testKey", "testValue");

        // Act: push the JsonObject onto the resolver's internal stack.
        resolver.push(jsonObject);

        // Assert: using reflection, verify that the top of the internal stack is the JsonObject we pushed.
        Field stackField = Resolver.class.getDeclaredField("stack");
        stackField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Deque<JsonObject> stack = (Deque<JsonObject>) stackField.get(resolver);

        // The stack should not be empty and its peek (top) should be the same instance we pushed.
        assertFalse("Stack should contain at least one element after push", stack.isEmpty());
        JsonObject top = stack.peek();
        assertSame("The JsonObject on top of the stack should be the one that was pushed", jsonObject, top);
    }
}
