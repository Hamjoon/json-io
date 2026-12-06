package com.cedarsoftware.io;

import com.cedarsoftware.io.reflect.Injector;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Deque;

import static org.junit.Assert.*;

public class Resolver_push_9_SBDTest {

    @Test
    public void testPush() throws Exception {
        // Arrange – create a mock JsonReader (Resolver needs it) and a concrete Resolver instance
        JsonReader mockReader = Mockito.mock(JsonReader.class);

        // Resolver is abstract, so we create an anonymous concrete subclass that implements the
        // abstract methods with no‑op behaviour.  Only the push() method (implemented in the
        // abstract class) is exercised by this test.
        Resolver resolver = new Resolver(mockReader) {
            @Override
            public Object resolve(JsonReader reader) {
                // No‑op implementation – not used in this test
                return null;
            }

            // If future versions of Resolver add more abstract methods, provide empty
            // implementations here to keep the test compiling.
        };

        // Create a JsonObject to push onto the resolver's internal stack
        JsonObject jsonObject = new JsonObject();

        // Act – push the JsonObject
        resolver.push(jsonObject);

        // Assert – use reflection to inspect the private 'stack' field
        Field stackField = Resolver.class.getDeclaredField("stack");
        stackField.setAccessible(true);
        Object stackObj = stackField.get(resolver);
        assertNotNull("Resolver's internal stack should not be null", stackObj);
        assertTrue("Resolver's internal stack should be a Deque", stackObj instanceof Deque);

        @SuppressWarnings("unchecked")
        Deque<JsonObject> stack = (Deque<JsonObject>) stackObj;

        // The stack should contain exactly one element, which is the JsonObject we pushed
        assertEquals("Stack size should be 1 after a single push", 1, stack.size());
        assertSame("Top of the stack should be the JsonObject that was pushed", jsonObject, stack.peek());
    }
}
