package com.cedarsoftware.io;

import com.cedarsoftware.io.Resolver;
import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;
import java.util.Collection;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/**
 * Tests for {@link Resolver#push(JsonObject)}.
 */
public class Resolver_push_9_STest {

    @Test
    public void testPush() {
        // Arrange
        Resolver resolver = new Resolver();
        JsonObject first = new JsonObject();
        JsonObject second = new JsonObject();

        // Act – first push
        resolver.push(first);

        // Assert – peek should return the object we just pushed
        assertSame("After first push, peek() should return the first object", first, resolver.peek());

        // Act – second push
        resolver.push(second);

        // Assert – peek should now return the second object
        assertSame("After second push, peek() should return the second object", second, resolver.peek());

        // Verify internal stack state via reflection (the stack field is private)
        try {
            Field stackField = Resolver.class.getDeclaredField("stack");
            stackField.setAccessible(true);
            Object stackObj = stackField.get(resolver);

            // The stack is expected to be a Collection (e.g., Deque or List)
            @SuppressWarnings("unchecked")
            Collection<JsonObject> stack = (Collection<JsonObject>) stackObj;

            // The stack should contain exactly two elements
            assertEquals("Stack size should be 2 after two pushes", 2, stack.size());

            // Convert to a list to check ordering (the last element should be the most recent push)
            List<JsonObject> asList = new ArrayList<>();
            for (Iterator<JsonObject> it = stack.iterator(); it.hasNext(); ) {
                asList.add(it.next());
            }

            // The last element in the internal collection should be the second object
            assertSame("The last element in the internal stack should be the second object",
                    second, asList.get(asList.size() - 1));
        } catch (NoSuchFieldException | IllegalAccessException e) {
            fail("Reflection failed while inspecting Resolver's internal stack: " + e);
        }
    }
}
