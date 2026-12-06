package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.Resolver;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.Set;

import static org.junit.Assert.*;

public class EmptySetFactory_newInstance_1_STest {

    @Test
    public void testNewInstance() {
        // Arrange
        EmptySetFactory factory = new EmptySetFactory();
        JsonObject dummyJson = new JsonObject();               // content is irrelevant for an empty set
        Resolver mockResolver = Mockito.mock(Resolver.class); // not used by the factory

        // Act
        Object result = factory.newInstance(Set.class, dummyJson, mockResolver);

        // Assert – result must be a Set, must be empty and must be immutable
        assertNotNull("Factory returned null", result);
        assertTrue("Result is not a Set", result instanceof Set);
        Set<?> set = (Set<?>) result;
        assertTrue("Set is not empty", set.isEmpty());

        // The set returned by EmptySetFactory should be unmodifiable (Collections.emptySet())
        try {
            // Use a raw Set to bypass the generic wildcard restriction
            ((Set) set).add(new Object());
            fail("Expected UnsupportedOperationException when adding to the empty set");
        } catch (UnsupportedOperationException expected) {
            // expected behaviour
        }
    }
}
