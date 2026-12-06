package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Deque;

import static org.junit.Assert.*;

public class Resolver_push_9_STest {

    /**
     * Minimal concrete implementation of the abstract {@link Resolver} so that we can
     * exercise the concrete {@code push} logic defined in the base class.
     */
    private static class TestResolver extends Resolver {
        // The abstract {@code resolveReference} method (and any others) are not needed for this test,
        // so we provide a no‑op implementation.
        @Override
        public Object resolveReference(String reference) {
            return null;
        }
    }

    @Test
    public void testPush() throws Exception {
        // Arrange: create a concrete Resolver and a JsonObject to push
        Resolver resolver = new TestResolver();
        JsonObject jsonObject = new JsonObject();
        jsonObject.put("key", "value"); // give it some content

        // Act: push the JsonObject onto the resolver
        resolver.push(jsonObject);

        // Assert: use reflection to inspect the internal stack of the resolver
        Field stackField = Resolver.class.getDeclaredField("stack");
        stackField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Deque<JsonObject> stack = (Deque<JsonObject>) stackField.get(resolver);

        // The stack should contain exactly one element, which is the object we pushed
        assertEquals("Stack size should be 1 after a single push", 1, stack.size());
        assertSame("The object on top of the stack should be the one that was pushed",
                jsonObject, stack.peek());
    }
}
