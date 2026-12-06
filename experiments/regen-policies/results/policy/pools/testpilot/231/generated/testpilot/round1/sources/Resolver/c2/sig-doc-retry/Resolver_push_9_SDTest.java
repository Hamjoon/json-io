package com.cedarsoftware.io;

import com.cedarsoftware.io.reflect.Injector;
import org.junit.Test;
import static org.junit.Assert.*;

import java.io.ByteArrayInputStream;
import java.io.StringReader;
import java.lang.reflect.Field;
import java.nio.charset.StandardCharsets;
import java.util.Deque;

/**
 * Tests the {@code Resolver#push(JsonObject)} method.
 */
public class Resolver_push_9_SDTest {

    /**
     * Minimal concrete Resolver implementation required for the test.
     */
    private static class TestResolver extends Resolver {
        TestResolver(JsonReader reader) {
            super(reader);
        }

        // The abstract {@code resolve()} method from {@code Resolver} is a no‑op for this test.
        @Override
        protected void resolve() {
            // intentionally empty
        }
    }

    @Test
    public void testPush() throws Exception {
        // -----------------------------------------------------------------
        // Arrange – create the objects needed for the test
        // -----------------------------------------------------------------
        // a minimal JsonReader (the Resolver needs a JsonReader instance)
        JsonReader reader = new JsonReader(
                new ByteArrayInputStream("{}" .getBytes(StandardCharsets.UTF_8)),
                null);
        Resolver resolver = new TestResolver(reader);

        // the JsonObject that will be pushed onto the Resolver's work stack
        JsonObject jsonObject = new JsonObject();
        jsonObject.put("name", "test");   // any content – not relevant for the push test

        // -----------------------------------------------------------------
        // Act – invoke the method under test
        // -----------------------------------------------------------------
        resolver.push(jsonObject);

        // -----------------------------------------------------------------
        // Assert – inspect the internal state of Resolver via reflection
        // -----------------------------------------------------------------
        // The Resolver keeps a private Deque<WorkItem> called "workStack"
        Field stackField = Resolver.class.getDeclaredField("workStack");
        stackField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Deque<Object> workStack = (Deque<Object>) stackField.get(resolver);

        // The stack must contain exactly one element after the push
        assertEquals("Work stack should contain one element after push", 1, workStack.size());

        // The top element of the stack is a Resolver.WorkItem (private static class)
        Object workItem = workStack.peek();   // peek returns the element at the head

        // Verify that the WorkItem's jsonObject field references the object we pushed
        Field jsonObjectField = workItem.getClass().getDeclaredField("jsonObject");
        jsonObjectField.setAccessible(true);
        Object storedJsonObject = jsonObjectField.get(workItem);
        assertSame("The stored JsonObject must be the same instance that was pushed",
                jsonObject, storedJsonObject);

        // Verify that the WorkItem's target field is still null (fields have not been moved yet)
        Field targetField = workItem.getClass().getDeclaredField("target");
        targetField.setAccessible(true);
        Object target = targetField.get(workItem);
        assertNull("The target of a newly pushed WorkItem must be null", target);
    }
}
