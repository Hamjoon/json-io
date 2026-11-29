package com.cedarsoftware.io;

import com.cedarsoftware.io.Resolver;
import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.lang.reflect.Field;
import java.util.Deque;
import java.util.Map;

/**
 * Tests the {@code Resolver#push(JsonObject)} method.
 *
 * The test verifies two aspects of the push operation:
 * <ul>
 *   <li>The supplied {@code JsonObject} is placed on the internal stack.</li>
 *   <li>If the {@code JsonObject} contains an {@code "$id"} field, the resolver registers the object
 *       in its internal {@code id → object} map.</li>
 * </ul>
 *
 * The internal state is inspected via reflection because the relevant fields are package‑private
 * in the production library.
 */
public class Resolver_push_8_STest {

    /**
     * A minimal concrete implementation of the abstract {@link Resolver} class.
     * Only the abstract methods are overridden with no‑op implementations because
     * the {@code push} logic (the method under test) lives in the base class.
     */
    private static class TestResolver extends Resolver {
        @Override
        public void addReference(Object reference) {
            // No‑op – not needed for this test
        }

        @Override
        public Object resolveReference(Object reference) {
            // No‑op – not needed for this test
            return null;
        }
    }

    @Test
    public void testPush() throws Exception {
        // Arrange: create a resolver and a JsonObject with an "$id" field.
        Resolver resolver = new TestResolver();
        JsonObject json = new JsonObject();
        json.put("$id", 42);               // the identifier used by the resolver
        json.put("name", "testObject");    // arbitrary payload

        // Act: push the JsonObject onto the resolver.
        resolver.push(json);

        // --------------------------------------------------------------------
        // Assert #1 – the JsonObject is now the top element of the internal stack.
        // --------------------------------------------------------------------
        Field stackField = Resolver.class.getDeclaredField("stack");
        stackField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Deque<JsonObject> stack = (Deque<JsonObject>) stackField.get(resolver);
        assertNotNull("Resolver's internal stack should not be null", stack);
        assertFalse("Resolver's internal stack should contain at least one element", stack.isEmpty());
        assertThat("The top of the stack must be the JsonObject that was pushed",
                stack.peek(), Matchers.sameInstance(json));

        // --------------------------------------------------------------------
        // Assert #2 – the JsonObject is registered in the internal id→object map.
        // --------------------------------------------------------------------
        Field objectsField = Resolver.class.getDeclaredField("objects");
        objectsField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Integer, Object> objects = (Map<Integer, Object>) objectsField.get(resolver);
        assertNotNull("Resolver's internal objects map should not be null", objects);
        assertTrue("Objects map must contain the id 42 after push", objects.containsKey(42));
        assertThat("The object stored for id 42 must be the same JsonObject that was pushed",
                objects.get(42), Matchers.sameInstance(json));
    }
}
