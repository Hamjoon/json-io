package com.cedarsoftware.io;

import com.cedarsoftware.io.Resolver;
import com.cedarsoftware.io.JsonObject;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Deque;

import static org.junit.Assert.*;

public class Resolver_push_8_SDTest {

    @Test
    public void testPush() throws Exception {
        // Arrange – create a Resolver and a JsonObject with an id and a target value
        Resolver resolver = new Resolver();

        JsonObject jsonObject = new JsonObject();
        jsonObject.id = 42L;                     // the reference id used by the resolver
        jsonObject.target = "testTargetValue"; // the Java peer that should be stored

        // Act – push the JsonObject onto the resolver's work stack
        resolver.push(jsonObject);

        // Assert – the top of the stack (peek) must be the same JsonObject we pushed
        assertSame("Resolver.peek() should return the JsonObject that was pushed",
                jsonObject, resolver.peek());

        // Assert – the resolver must be able to resolve the id to the target object
        assertEquals("Resolver.resolveReference(id) should return the target object",
                "testTargetValue", resolver.resolveReference(42L));

        // Assert – internal work stack size must be exactly one after a single push
        Field stackField = Resolver.class.getDeclaredField("workStack");
        stackField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Deque<JsonObject> workStack = (Deque<JsonObject>) stackField.get(resolver);
        assertEquals("Work stack should contain exactly one element after push",
                1, workStack.size());
    }
}
