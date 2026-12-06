package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Deque;

import static org.junit.Assert.*;

public class Resolver_push_8_SDTest {

    @Test
    public void testPush() throws Exception {
        // Arrange – create a concrete Resolver (Resolver is abstract) and a JsonObject with an id and a target value
        Resolver resolver = new Resolver() {
            // No abstract methods to implement in the current library version
        };

        JsonObject jsonObject = new JsonObject();
        jsonObject.id = 42L;                     // the reference id used by the resolver
        jsonObject.target = "testTargetValue"; // the Java peer that should be stored

        // Act – push the JsonObject onto the resolver's work stack
        resolver.push(jsonObject);

        // -----------------------------------------------------------------
        // Use reflection to call the non‑public API that the original test
        // expected to be public (peek and resolveReference). This keeps the
        // test compatible with the library version where those methods are
        // package‑private or protected.
        // -----------------------------------------------------------------
        Method peekMethod = Resolver.class.getDeclaredMethod("peek");
        peekMethod.setAccessible(true);
        JsonObject peeked = (JsonObject) peekMethod.invoke(resolver);
        assertSame("Resolver.peek() should return the JsonObject that was pushed",
                jsonObject, peeked);

        Method resolveMethod = Resolver.class.getDeclaredMethod("resolveReference", long.class);
        resolveMethod.setAccessible(true);
        Object resolved = resolveMethod.invoke(resolver, 42L);
        assertEquals("Resolver.resolveReference(id) should return the target object",
                "testTargetValue", resolved);

        // Assert – internal work stack size must be exactly one after a single push
        Field stackField = Resolver.class.getDeclaredField("workStack");
        stackField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Deque<JsonObject> workStack = (Deque<JsonObject>) stackField.get(resolver);
        assertEquals("Work stack should contain exactly one element after push",
                1, workStack.size());
    }
}
