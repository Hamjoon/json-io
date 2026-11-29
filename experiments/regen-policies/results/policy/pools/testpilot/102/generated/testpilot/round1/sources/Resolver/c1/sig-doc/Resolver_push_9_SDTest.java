package com.cedarsoftware.io;

import com.cedarsoftware.io.Resolver;
import com.cedarsoftware.io.JsonReader;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.sameInstance;
import org.mockito.Mockito;

/**
 * Tests the {@code Resolver#push(JsonObject)} method.
 */
public class Resolver_push_9_SDTest {

    @Test
    public void testPush() {
        // Arrange – a mock JsonReader (Resolver only needs a reference)
        JsonReader mockReader = Mockito.mock(JsonReader.class);
        Resolver resolver = new Resolver(mockReader);

        // A fresh JsonObject to push onto the resolver's work stack
        JsonReader.JsonObject jsonObject = new JsonReader.JsonObject();

        // The stack should be empty before the push
        assertNull("Stack should be empty before push", resolver.peek());

        // Act – push the JsonObject
        resolver.push(jsonObject);

        // Assert – the object on top of the stack is the same instance we pushed
        JsonReader.JsonObject top = resolver.peek();
        assertNotNull("Stack should contain an element after push", top);
        assertThat("Top of stack should be the same instance that was pushed", top, sameInstance(jsonObject));
    }
}
