package com.cedarsoftware.io;

import com.cedarsoftware.io.Resolver;
import com.cedarsoftware.io.JsonReader;
import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import org.mockito.invocation.InvocationOnMock;
import org.mockito.stubbing.Answer;

import java.lang.reflect.Field;
import java.util.Deque;

/**
 * Tests the {@code push(JsonObject)} method of {@link Resolver}.
 */
public class Resolver_push_8_SBDTest {

    @Test
    public void testPush() throws Exception {
        // Arrange: create a Resolver with a mocked JsonReader (its behavior is irrelevant for this test)
        JsonReader mockReader = Mockito.mock(JsonReader.class);

        // Use Mockito to create a mock of the abstract Resolver that calls real methods
        // (so the concrete push() implementation is exercised) while using the real constructor.
        Resolver resolver = Mockito.mock(
                Resolver.class,
                Mockito.withSettings()
                        .useConstructor(mockReader)          // invoke the real constructor
                        .defaultAnswer(Mockito.CALLS_REAL_METHODS) // call real methods for non‑abstract ones
        );

        // Create a JsonObject to be pushed onto the Resolver's internal stack
        JsonObject jsonObject = new JsonObject();

        // Act: push the JsonObject
        resolver.push(jsonObject);

        // Assert: the internal stack contains the JsonObject as its top element
        Field stackField = Resolver.class.getDeclaredField("stack");
        stackField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Deque<JsonObject> stack = (Deque<JsonObject>) stackField.get(resolver);

        assertEquals("Stack should contain exactly one element after push", 1, stack.size());
        assertSame("The top element of the stack should be the JsonObject that was pushed",
                jsonObject, stack.peek());
    }
}
