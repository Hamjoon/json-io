package com.cedarsoftware.io;

import com.cedarsoftware.io.Resolver;
import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;

public class Resolver_push_8_SBTest {

    @Test
    public void testPush() {
        // Arrange: create a Resolver and a JsonObject to push
        Resolver resolver = new Resolver();
        JsonObject jsonObject = new JsonObject();

        // Pre‑condition: the stack should be empty (peek returns null)
        assertNull("Stack should be empty before push", resolver.peek());

        // Act: push the JsonObject onto the Resolver's stack
        resolver.push(jsonObject);

        // Assert: the object is now on top of the stack
        assertSame("Object on top of stack should be the one that was pushed", jsonObject, resolver.peek());

        // Additional sanity check: pop should return the same object and leave the stack empty again
        JsonObject popped = resolver.pop();
        assertSame("Popped object should be the same as the pushed object", jsonObject, popped);
        assertNull("Stack should be empty after pop", resolver.peek());
    }
}
