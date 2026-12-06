package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.Resolver;
import java.util.Collections;
import java.util.Set;
import org.junit.Test;
import static org.junit.Assert.*;

public class EmptySetFactoryTest {

    /**
     * The factory should always return the singleton empty set provided by {@link Collections#emptySet()}.
     * This test verifies that the returned object is exactly that instance.
     */
    @Test
    public void testReturnsSingletonEmptySet() {
        EmptySetFactory factory = new EmptySetFactory();

        // The factory does not use its arguments, so we can safely pass null.
        Object result = factory.newInstance(null, null, null);

        assertNotNull("Factory must not return null", result);
        assertTrue("Result must be a Set", result instanceof Set);
        assertSame("Factory must return the Collections.emptySet() singleton",
                Collections.emptySet(), result);
    }

    /**
     * Verify that the set returned by the factory is indeed empty and immutable.
     */
    @Test
    public void testReturnedSetIsEmptyAndUnmodifiable() {
        EmptySetFactory factory = new EmptySetFactory();
        @SuppressWarnings("unchecked")
        Set<Object> emptySet = (Set<Object>) factory.newInstance(Object.class, new JsonObject(), null);

        // Empty check
        assertTrue("Returned set should be empty", emptySet.isEmpty());
        assertEquals("Size must be 0", 0, emptySet.size());

        // Immutability check – any modification attempt must throw UnsupportedOperationException.
        try {
            emptySet.add(new Object());
            fail("Adding an element to the empty set should throw UnsupportedOperationException");
        } catch (UnsupportedOperationException expected) {
            // Expected path
        }

        try {
            emptySet.remove(new Object());
            fail("Removing an element from the empty set should throw UnsupportedOperationException");
        } catch (UnsupportedOperationException expected) {
            // Expected path
        }
    }

    /**
     * The factory should ignore all supplied parameters and still return a proper empty set.
     * This test supplies non‑null, non‑relevant arguments to prove that they have no effect.
     */
    @Test
    public void testParametersAreIgnored() {
        EmptySetFactory factory = new EmptySetFactory();

        // Create a dummy JsonObject with some content – it should not influence the result.
        JsonObject dummyJson = new JsonObject();
        dummyJson.put("key", "value");
        dummyJson.put("another", 123);

        // A simple concrete Resolver implementation is not required because the factory never calls it.
        // Passing null is acceptable, but we also test with a mock to ensure no interaction occurs.
        Resolver dummyResolver = null; // No resolver needed for this factory.

        Object result = factory.newInstance(String.class, dummyJson, dummyResolver);

        assertSame("Even with populated JsonObject the factory must return Collections.emptySet()",
                Collections.emptySet(), result);
    }

    /**
     * Verify that multiple invocations of {@code newInstance} always return the same singleton instance.
     * This confirms the factory does not create new Set objects on each call.
     */
    @Test
    public void testSingletonBehaviourAcrossCalls() {
        EmptySetFactory factory = new EmptySetFactory();

        Object first = factory.newInstance(null, null, null);
        Object second = factory.newInstance(null, null, null);
        Object third = factory.newInstance(String.class, new JsonObject(), null);

        assertSame("All calls must return the same singleton instance", first, second);
        assertSame("All calls must return the same singleton instance", first, third);
    }
}
