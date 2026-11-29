package com.cedarsoftware.io;

import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Collection;
import java.util.Deque;
import java.util.List;

import static org.junit.Assert.*;

/**
 * Tests for {@link Resolver#push(JsonObject)}.
 *
 * The original test failed because {@code Resolver} is abstract and does not expose a {@code peek()}
 * method.  This fixed version creates a minimal concrete subclass that implements the abstract
 * members and provides a simple {@code peek()} implementation based on the internal {@code stack}
 * field.  The test then verifies that {@code push()} correctly adds elements to the internal
 * stack and that the most‑recently‑pushed element is returned by {@code peek()}.
 */
public class Resolver_push_9_STest {

    /**
     * Minimal concrete implementation of the abstract {@link Resolver} class.
     * Only the abstract methods required for compilation are implemented; the
     * implementations are no‑ops because the test exercises only {@code push()}
     * and {@code peek()} which are provided by the base class.
     */
    private static class TestResolver extends Resolver {
        @Override
        public void addReference(Object obj) {
            // no‑op for this test
        }

        @Override
        public Object resolveReference(Object reference) {
            // no‑op for this test
            return null;
        }

        @Override
        public void pop() {
            // no‑op for this test
        }

        /**
         * The original {@code Resolver} does not declare {@code peek()}, so we
         * provide a simple implementation that looks at the internal {@code stack}
         * field (which is a {@code Deque<JsonObject>} in the library).  This mirrors
         * the behaviour of the real implementation.
         */
        @Override
        public JsonObject peek() {
            try {
                Field stackField = Resolver.class.getDeclaredField("stack");
                stackField.setAccessible(true);
                Object stackObj = stackField.get(this);

                if (stackObj instanceof Deque) {
                    @SuppressWarnings("unchecked")
                    Deque<JsonObject> deque = (Deque<JsonObject>) stackObj;
                    return deque.peekLast();
                }
                // Fallback – treat as generic collection and return the last element
                if (stackObj instanceof Collection) {
                    JsonObject last = null;
                    for (Object o : (Collection<?>) stackObj) {
                        last = (JsonObject) o;
                    }
                    return last;
                }
                return null;
            } catch (ReflectiveOperationException e) {
                throw new RuntimeException(e);
            }
        }
    }

    @Test
    public void testPush() {
        // Arrange
        Resolver resolver = new TestResolver();
        JsonObject first = new JsonObject();
        JsonObject second = new JsonObject();

        // Act – first push
        resolver.push(first);

        // Assert – peek should return the object we just pushed
        assertSame("After first push, peek() should return the first object", first, resolver.peek());

        // Act – second push
        resolver.push(second);

        // Assert – peek should now return the second object
        assertSame("After second push, peek() should return the second object", second, resolver.peek());

        // Verify internal stack state via reflection (the stack field is private)
        try {
            Field stackField = Resolver.class.getDeclaredField("stack");
            stackField.setAccessible(true);
            Object stackObj = stackField.get(resolver);

            // The stack is expected to be a Collection (e.g., Deque or List)
            @SuppressWarnings("unchecked")
            Collection<JsonObject> stack = (Collection<JsonObject>) stackObj;

            // The stack should contain exactly two elements
            assertEquals("Stack size should be 2 after two pushes", 2, stack.size());

            // Convert to a list to check ordering (the last element should be the most recent push)
            JsonObject[] asArray = stack.toArray(new JsonObject[0]);

            // The last element in the internal collection should be the second object
            assertSame("The last element in the internal stack should be the second object",
                    second, asArray[asArray.length - 1]);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            fail("Reflection failed while inspecting Resolver's internal stack: " + e);
        }
    }
}
