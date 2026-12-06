package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.Resolver;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.Arrays;
import java.util.List;
import java.util.Set;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.containsString;

/**
 * Fixed test for {@link ImmutableSetFactory#newInstance(Class, JsonObject, Resolver)}.
 *
 * The original test failed because the {@code JsonObject} did not contain the
 * {@code "$type"} entry that the factory expects in order to know which concrete
 * Set implementation to instantiate before wrapping it with an unmodifiable view.
 * Adding the type information allows the factory to correctly populate the set
 * with the supplied values.
 */
public class ImmutableSetFactory_newInstance_1_STest {

    @Test
    public void testNewInstance() {
        // Arrange – build a JsonObject that mimics the JSON‑IO representation of a Set
        JsonObject jObj = new JsonObject();

        // json‑io stores collection elements under "$values"
        List<Integer> values = Arrays.asList(10, 20, 30);
        jObj.put("$values", values);

        // The factory also expects a "$type" entry that tells it which concrete
        // Set implementation to create before making it immutable.
        // Using a standard mutable implementation (HashSet) works for the test.
        jObj.put("$type", "java.util.HashSet");

        // Resolver is not used by ImmutableSetFactory for this scenario
        Resolver resolver = Mockito.mock(Resolver.class);

        ImmutableSetFactory factory = new ImmutableSetFactory();

        // Act – create the immutable set instance
        Object result = factory.newInstance(Set.class, jObj, resolver);

        // Assert – the result is a Set containing the expected elements
        assertTrue("Result should be a Set", result instanceof Set);
        @SuppressWarnings("unchecked")
        Set<Integer> set = (Set<Integer>) result;

        assertEquals("Set should contain exactly three elements", 3, set.size());
        assertTrue("Set should contain 10", set.contains(10));
        assertTrue("Set should contain 20", set.contains(20));
        assertTrue("Set should contain 30", set.contains(30));

        // Assert – the Set is immutable (unmodifiable)
        try {
            set.add(40);
            fail("Expected UnsupportedOperationException when adding to immutable set");
        } catch (UnsupportedOperationException ignored) {
            // expected
        }

        // Optional – verify the concrete class name hints at an unmodifiable wrapper
        assertThat("Implementation class should indicate unmodifiable",
                set.getClass().getName(), containsString("Unmodifiable"));
    }
}
