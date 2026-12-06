package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.Resolver;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.Collections;
import java.util.Set;

import static org.junit.Assert.*;

public class EmptySetFactory_newInstance_1_SBTest {

    @Test
    public void testNewInstance() {
        // Arrange
        EmptySetFactory factory = new EmptySetFactory();
        JsonObject jsonObject = new JsonObject();               // parameters are ignored
        Resolver resolver = Mockito.mock(Resolver.class);      // parameters are ignored

        // Act
        Object result = factory.newInstance(Set.class, jsonObject, resolver);

        // Assert: result should be the canonical empty set instance
        assertNotNull("Result should not be null", result);
        assertTrue("Result should be a Set", result instanceof Set);
        Set<?> set = (Set<?>) result;
        assertSame("Should return Collections.emptySet()", Collections.emptySet(), set);
        assertTrue("Set should be empty", set.isEmpty());

        // Assert: the set must be immutable (UnsupportedOperationException on add)
        @SuppressWarnings("unchecked")
        Set<Object> mutableView = (Set<Object>) set; // raw view to allow compile‑time add
        try {
            mutableView.add("test");
            fail("Expected UnsupportedOperationException when adding to the empty set");
        } catch (UnsupportedOperationException expected) {
            // expected behavior
        }
    }
}
