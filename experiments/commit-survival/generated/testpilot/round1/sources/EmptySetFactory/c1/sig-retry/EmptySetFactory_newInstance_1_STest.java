package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.Resolver;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.Collections;
import java.util.Set;

/**
 * Tests for {@link EmptySetFactory#newInstance(Class, JsonObject, Resolver)}.
 */
public class EmptySetFactory_newInstance_1_STest {

    @Test
    public void testNewInstance() {
        // Arrange
        EmptySetFactory factory = new EmptySetFactory();
        JsonObject jsonObject = Mockito.mock(JsonObject.class);
        Resolver resolver = Mockito.mock(Resolver.class);

        // Act
        Object result = factory.newInstance(Set.class, jsonObject, resolver);

        // Assert
        assertNotNull("Factory should not return null", result);
        assertTrue("Result should be a Set", result instanceof Set);
        Set<?> set = (Set<?>) result;

        // The set must be empty
        assertTrue("Returned set should be empty", set.isEmpty());

        // The implementation should be the immutable empty set from Collections
        assertThat("Returned set should be the canonical empty set instance",
                set, Matchers.sameInstance(Collections.emptySet()));

        // The set must be immutable – attempts to modify should throw
        // Use a raw Set reference to bypass the generic capture restriction
        @SuppressWarnings("unchecked")
        Set rawSet = (Set) set;
        try {
            rawSet.add("test");
            fail("Adding an element to the empty set should throw UnsupportedOperationException");
        } catch (UnsupportedOperationException expected) {
            // expected behaviour
        }
    }
}
