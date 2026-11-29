package com.cedarsoftware.io;

import com.cedarsoftware.io.Resolver;
import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;

public class Resolver_push_8_STest {

    @Test
    public void testPush() {
        // Arrange: create a concrete instance of the abstract Resolver via an anonymous subclass
        Resolver resolver = new Resolver() {};

        JsonObject first = new JsonObject();
        JsonObject second = new JsonObject();

        // Act & Assert: after each push, peek() should return the most‑recently‑pushed object
        resolver.push(first);
        assertSame("Resolver.peek() should return the first object after first push", first, resolver.peek());

        resolver.push(second);
        assertSame("Resolver.peek() should return the second object after second push", second, resolver.peek());

        // Verify the internal ordering by popping and checking the returned objects
        JsonObject poppedSecond = resolver.pop();
        assertSame("First pop should return the second object that was pushed", second, poppedSecond);

        JsonObject poppedFirst = resolver.pop();
        assertSame("Second pop should return the first object that was pushed", first, poppedFirst);

        // After all pops, the resolver should be empty (peek returns null)
        assertNull("Resolver.peek() should be null after all objects are popped", resolver.peek());
    }
}
