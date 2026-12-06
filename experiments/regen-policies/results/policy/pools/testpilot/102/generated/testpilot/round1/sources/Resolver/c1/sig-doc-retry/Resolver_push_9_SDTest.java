package com.cedarsoftware.io;

import com.cedarsoftware.io.Resolver;
import com.cedarsoftware.io.JsonReader;
import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Deque;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.sameInstance;

/**
 * Tests the {@code Resolver#push(JsonObject)} method.
 *
 * The original test tried to instantiate {@code Resolver} directly and used
 * {@code JsonReader.JsonObject}, both of which are not available in the current
 * library version.  This fixed version creates a real (but mocked) {@code Resolver}
 * instance via Mockito, uses the top‑level {@code JsonObject} class, and inspects
 * the internal stack via reflection (the stack is a protected field in
 * {@code Resolver}).  This allows us to verify that {@code push} really adds the
 * supplied object to the top of the stack.
 */
public class Resolver_push_9_SDTest {

    @Test
    public void testPush() throws Exception {
        // Arrange – a mock JsonReader (Resolver only needs a reference)
        JsonReader mockReader = Mockito.mock(JsonReader.class);

        // Create a concrete Resolver instance that calls real methods.
        // Mockito will generate a subclass of the abstract Resolver.
        Resolver resolver = Mockito.mock(
                Resolver.class,
                Mockito.withSettings()
                        .useConstructor(mockReader)          // invoke the protected ctor
                        .defaultAnswer(Mockito.CALLS_REAL_METHODS) // call real methods
        );

        // A fresh JsonObject to push onto the resolver's work stack
        JsonObject jsonObject = new JsonObject();

        // Access the protected 'stack' field inside Resolver
        Field stackField = Resolver.class.getDeclaredField("stack");
        stackField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Deque<JsonObject> stack = (Deque<JsonObject>) stackField.get(resolver);

        // The stack should be empty before the push
        assertTrue("Stack should be empty before push", stack.isEmpty());

        // Act – push the JsonObject
        resolver.push(jsonObject);

        // Assert – the object on top of the stack is the same instance we pushed
        assertFalse("Stack should contain an element after push", stack.isEmpty());
        JsonObject top = stack.peek();   // peek without removing
        assertNotNull("Top of stack should not be null", top);
        assertThat("Top of stack should be the same instance that was pushed", top, sameInstance(jsonObject));
    }
}
