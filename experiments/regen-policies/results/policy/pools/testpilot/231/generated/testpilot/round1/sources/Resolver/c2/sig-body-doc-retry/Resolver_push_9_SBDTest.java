package com.cedarsoftware.io;

import com.cedarsoftware.io.reflect.Injector;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Deque;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

/**
 * Tests for {@link Resolver#push(JsonObject)}.
 *
 * The original test tried to instantiate {@link Resolver} directly, but {@code Resolver}
 * is abstract.  We create a mock that calls real methods (so the concrete logic in
 * {@code push} is exercised) while providing dummy implementations for the abstract
 * members.
 */
public class Resolver_push_9_SBDTest {

    @Test
    public void testPush() throws Exception {
        // Arrange: create a mock Resolver that delegates to real methods.
        Resolver resolver = mock(Resolver.class, CALLS_REAL_METHODS);

        // The mock needs to have a concrete implementation for any abstract methods.
        // By using CALLS_REAL_METHODS, Mockito will provide no‑op implementations for
        // those methods (returning default values) which is sufficient for this test.
        // No further stubbing is required.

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
