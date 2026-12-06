package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.Resolver;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.Collections;
import java.util.NavigableSet;

/**
 * Tests for {@link EmptyNavigableSetFactory#newInstance(Class, JsonObject, Resolver)}.
 */
public class EmptyNavigableSetFactory_newInstance_1_SBTest {

    @Test
    public void testNewInstance() {
        // Arrange: create the factory and dummy arguments.
        EmptyNavigableSetFactory factory = new EmptyNavigableSetFactory();

        // JsonObject and Resolver are not used by the implementation, but we provide mocks
        // to verify that the method does not interact with them.
        JsonObject mockJson = Mockito.mock(JsonObject.class);
        Resolver mockResolver = Mockito.mock(Resolver.class);

        // Act: invoke the method under test.
        Object result = factory.newInstance(NavigableSet.class, mockJson, mockResolver);

        // Assert: the result should be a NavigableSet, empty, immutable and the canonical empty instance.
        assertTrue("Result should be a NavigableSet", result instanceof NavigableSet);
        @SuppressWarnings("unchecked")
        NavigableSet<Object> set = (NavigableSet<Object>) result;

        // It must be empty.
        assertTrue("Set should be empty", set.isEmpty());

        // It must be the same instance returned by Collections.emptyNavigableSet().
        assertSame("Should return the singleton empty navigable set",
                Collections.emptyNavigableSet(), set);

        // Verify immutability – any modification attempt should throw UnsupportedOperationException.
        try {
            set.add("test");
            fail("Adding to the empty navigable set should throw UnsupportedOperationException");
        } catch (UnsupportedOperationException expected) {
            // expected behavior
        }

        // Verify that the factory did not interact with the mocks.
        Mockito.verifyNoInteractions(mockJson, mockResolver);
    }
}
