package com.cedarsoftware.io;

import com.cedarsoftware.io.Resolver;
import com.cedarsoftware.io.JsonObject;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Deque;
import java.util.Stack;

import static org.junit.Assert.*;

public class Resolver_push_8_SBTest {

    /**
     * Minimal concrete Resolver implementation required for the test.
     * The abstract methods are implemented as no‑ops because the test only
     * exercises the stack handling logic provided by the base class.
     */
    private static final class TestResolver extends Resolver {
        @Override
        public Object resolveReference(String ref) {
            return null;
        }

        @Override
        public void addReference(Object obj, String ref) {
            // no‑op for this test
        }
    }

    @Test
    public void testPush() throws Exception {
        // Arrange: create a Resolver and a JsonObject to push
        Resolver resolver = new TestResolver();
        JsonObject json = new JsonObject();

        // Use reflection to obtain the private stack field inside Resolver
        Field stackField = Resolver.class.getDeclaredField("stack");
        stackField.setAccessible(true);
        Object stackObj = stackField.get(resolver);

        // The stack may be a Deque (ArrayDeque) or a Stack; handle both
        int sizeBefore;
        Object topBefore = null;
        if (stackObj instanceof Deque) {
            Deque<?> deque = (Deque<?>) stackObj;
            sizeBefore = deque.size();
            topBefore = deque.peekLast(); // last element is the top of the stack
        } else if (stackObj instanceof Stack) {
            Stack<?> stack = (Stack<?>) stackObj;
            sizeBefore = stack.size();
            topBefore = stack.isEmpty() ? null : stack.peek();
        } else {
            fail("Resolver.stack is of an unexpected type: " + stackObj.getClass());
            return; // unreachable, but keeps compiler happy
        }

        // Act: push the JsonObject onto the resolver
        resolver.push(json);

        // Assert: the stack size increased by one and the top element is the JsonObject we pushed
        int sizeAfter;
        Object topAfter;
        if (stackObj instanceof Deque) {
            Deque<?> deque = (Deque<?>) stackObj;
            sizeAfter = deque.size();
            topAfter = deque.peekLast();
        } else {
            Stack<?> stack = (Stack<?>) stackObj;
            sizeAfter = stack.size();
            topAfter = stack.peek();
        }

        assertEquals("Stack size should increase by one after push", sizeBefore + 1, sizeAfter);
        assertSame("Top of the stack should be the JsonObject that was pushed", json, topAfter);

        // Ensure that the previous top (if any) is now the element just below the new top
        if (topBefore != null) {
            if (stackObj instanceof Deque) {
                @SuppressWarnings("unchecked")
                Deque<Object> rawDeque = (Deque<Object>) stackObj;
                // Remove the element we just added
                rawDeque.removeLast();
                // Verify the new top matches the previous top
                assertSame("Element below the new top should be the previous top", topBefore, rawDeque.peekLast());
                // Restore state for cleanliness
                rawDeque.addLast(json);
            } else {
                @SuppressWarnings("unchecked")
                Stack<Object> rawStack = (Stack<Object>) stackObj;
                // Pop the element we just added
                rawStack.pop();
                // Verify the new top matches the previous top
                assertSame("Element below the new top should be the previous top", topBefore, rawStack.peek());
                // Restore state
                rawStack.push(json);
            }
        }
    }
}
