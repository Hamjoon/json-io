package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;

public class Resolver_push_8_SBTest {

    /**
     * Concrete subclass of the abstract {@link Resolver} that exposes the
     * stack manipulation methods as {@code public} so they can be used in the test.
     */
    private static class TestResolver extends Resolver {
        @Override
        public void push(JsonObject obj) {
            super.push(obj);
        }

        @Override
        public JsonObject pop() {
            return super.pop();
        }

        @Override
        public JsonObject peek() {
            return super.peek();
        }
    }

    @Test
    public void testPush() {
        // Arrange: create a concrete Resolver and a JsonObject to push
        TestResolver resolver = new TestResolver();
        JsonObject jsonObject = new JsonObject();

        // Pre‑condition: the stack should be empty (peek returns null)
        assertNull("Stack should be empty before push", resolver.peek());

        // Act: push the JsonObject onto the Resolver's stack
        resolver.push(jsonObject);

        // Assert: the object is now on top of the stack
        assertSame("Object on top of stack should be the one that was pushed",
                jsonObject, resolver.peek());

        // Additional sanity check: pop should return the same object and leave the stack empty again
        JsonObject popped = resolver.pop();
        assertSame("Popped object should be the same as the pushed object",
                jsonObject, popped);
        assertNull("Stack should be empty after pop", resolver.peek());
    }
}
