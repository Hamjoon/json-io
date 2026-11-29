package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Deque;

import static org.junit.Assert.*;

public class Resolver_push_9_SBTest {

    /**
     * Minimal concrete implementation of the abstract {@link Resolver} class.
     * Only the abstract methods are overridden with simple stub implementations
     * sufficient for exercising the {@code push} method in the test.
     */
    private static class TestResolver extends Resolver {
        @Override
        public Class<?> resolveClass(String className) throws ClassNotFoundException {
            // Stub implementation – not used in this test
            return null;
        }

        @Override
        public Object resolveObject(Object obj) {
            // Stub implementation – not used in this test
            return obj;
        }

        @Override
        public Object resolveReference(Object reference) {
            // Stub implementation – not used in this test
            return reference;
        }

        @Override
        public Object resolveEnum(Object enumObj) {
            // Stub implementation – not used in this test
            return enumObj;
        }
    }

    @Test
    public void testPush() throws Exception {
        // Arrange: create a concrete Resolver and a JsonObject to push
        Resolver resolver = new TestResolver();
        JsonObject jsonObject = new JsonObject();

        // Act: push the JsonObject onto the resolver's internal stack
        resolver.push(jsonObject);

        // Assert: the internal stack should contain exactly the pushed object at its top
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
