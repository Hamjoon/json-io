package com.cedarsoftware.io;

import com.cedarsoftware.io.Resolver;
import com.cedarsoftware.io.JsonObject;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Deque;
import java.util.Stack;

import static org.junit.Assert.*;

public class Resolver_push_8_SBTest {

    @Test
    public void testPush() throws Exception {
        // Arrange: create a Resolver and a JsonObject to push
        Resolver resolver = new Resolver();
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
                Deque<?> deque = (Deque<?>) stackObj;
                // Remove the top we just added and check the new top
                deque.removeLast();
                assertSame("Element below the new top should be the previous top", topBefore, deque.peekLast());
                // Restore state for cleanliness
                deque.addLast(json);
            } else {
                Stack<?> stack = (Stack<?>) stackObj;
                stack.pop(); // remove the JsonObject we just pushed
                assertSame("Element below the new top should be the previous top", topBefore, stack.peek());
                // Restore state
                stack.push(json);
            }
        }
    }
}
