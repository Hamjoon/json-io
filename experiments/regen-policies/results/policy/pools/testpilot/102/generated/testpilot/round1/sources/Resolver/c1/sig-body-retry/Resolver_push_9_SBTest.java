package com.cedarsoftware.io;

import com.cedarsoftware.io.Resolver;
import com.cedarsoftware.io.JsonReader;
import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Deque;

import static org.junit.Assert.*;

public class Resolver_push_9_SBTest {

    @Test
    public void testPush() throws Exception {
        // Arrange – create a Resolver with a mocked JsonReader (its behaviour is irrelevant for this test)
        JsonReader mockReader = Mockito.mock(JsonReader.class);

        // Resolver is abstract, so we create an anonymous concrete subclass that implements the
        // abstract methods with no‑op behaviour – we only need the push() implementation.
        Resolver resolver = new Resolver(mockReader) {
            @Override
            public Object resolve(JsonObject jsonObject) {
                return null;
            }

            @Override
            public void resolve(JsonObject jsonObject, Object target) {
                // no‑op
            }

            @Override
            public Object resolve(JsonObject jsonObject, Class<?> type) {
                return null;
            }

            @Override
            public void resolve(JsonObject jsonObject, Object target, Class<?> type) {
                // no‑op
            }
        };

        // Create a JsonObject to push onto the resolver's internal stack
        JsonObject jsonObject = new JsonObject();

        // Act – push the JsonObject
        resolver.push(jsonObject);

        // Assert – use reflection to inspect the private 'stack' field
        Field stackField = Resolver.class.getDeclaredField("stack");
        stackField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Deque<JsonObject> stack = (Deque<JsonObject>) stackField.get(resolver);

        // The stack should contain exactly one element and that element must be the same instance we pushed
        assertEquals("Stack size should be 1 after a single push", 1, stack.size());
        assertSame("The object on top of the stack should be the one that was pushed", jsonObject, stack.peek());
    }
}
