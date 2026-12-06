package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.JsonReader;
import com.cedarsoftware.io.Resolver;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Deque;

import static org.junit.Assert.*;

public class Resolver_push_8_SDTest {

    @Test
    public void testPush() throws Exception {
        // Arrange – a Resolver with a mocked JsonReader and a fresh JsonObject
        JsonReader mockReader = Mockito.mock(JsonReader.class);

        // Resolver is abstract, so we create a mock that calls real methods for the
        // concrete parts (including push) while leaving abstract methods stubbed.
        Resolver resolver = Mockito.mock(
                Resolver.class,
                Mockito.withSettings()
                        .useConstructor(mockReader)          // invoke the real constructor
                        .defaultAnswer(Mockito.CALLS_REAL_METHODS) // call real methods where possible
        );

        JsonObject jsonObject = new JsonObject();

        // Act – push the JsonObject onto the Resolver's work stack
        resolver.push(jsonObject);

        // Assert – the private workStack field now contains the JsonObject as its top element
        Field stackField = Resolver.class.getDeclaredField("workStack");
        stackField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Deque<JsonObject> workStack = (Deque<JsonObject>) stackField.get(resolver);

        assertNotNull("workStack should have been created", workStack);
        assertEquals("workStack should contain exactly one element after push", 1, workStack.size());
        assertSame(
                "The element on top of the workStack should be the JsonObject that was pushed",
                jsonObject,
                workStack.peek()
        );
    }
}
