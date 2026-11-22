package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.JsonReader;
import com.cedarsoftware.io.Resolver;
import com.cedarsoftware.io.ReadOptions;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import org.junit.Test;
import static org.junit.Assert.*;

public class EmptySetFactoryTest {

    /* -----------------------------------------------------------------
     *  Basic functionality tests
     * ----------------------------------------------------------------- */

    @Test
    public void testNewInstanceReturnsEmptySet() {
        EmptySetFactory factory = new EmptySetFactory();
        JsonObject json = new JsonObject();
        Resolver resolver = new JsonReader(new ReadOptions()).getResolver();

        Object result = factory.newInstance(String.class, json, resolver);
        assertTrue("Result should be a Set", result instanceof Set);
        Set<?> set = (Set<?>) result;
        assertTrue("Set must be empty", set.isEmpty());
        // Collections.emptySet() returns a singleton – verify the same instance
        assertSame("Should be the singleton empty set", Collections.emptySet(), set);
    }

    @Test
    public void testIsObjectFinalDefault() {
        EmptySetFactory factory = new EmptySetFactory();
        // The library’s default implementation returns false; ensure it does not throw.
        assertFalse("Factory should not consider objects final by default", factory.isObjectFinal());
    }

    @Test
    public void testGatherRemainingValuesDoesNothing() {
        EmptySetFactory factory = new EmptySetFactory();
        Resolver resolver = new JsonReader(new ReadOptions()).getResolver();
        JsonObject json = new JsonObject();

        List<Object> arguments = new ArrayList<>();
        arguments.add("pre-existing");
        Set<String> excluded = new HashSet<>();
        excluded.add("field");

        factory.gatherRemainingValues(resolver, json, arguments, excluded);

        // Verify that the collections are unchanged.
        assertEquals("Arguments list size should stay 1", 1, arguments.size());
        assertEquals("Argument value must stay unchanged", "pre-existing", arguments.get(0));
        assertEquals("Excluded set size should stay 1", 1, excluded.size());
        assertTrue("Excluded set must still contain 'field'", excluded.contains("field"));
    }

    /* -----------------------------------------------------------------
     *  Edge‑case / exception tests
     * ----------------------------------------------------------------- */

    @Test
    public void testNewInstanceWithNullParameters() {
        EmptySetFactory factory = new EmptySetFactory();

        // All parameters null – method must still return the empty set.
        Object result = factory.newInstance(null, null, null);
        assertSame("Should still return the singleton empty set", Collections.emptySet(), result);
        assertTrue("Returned set must be empty", ((Set<?>) result).isEmpty());
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testReturnedSetIsUnmodifiable() {
        EmptySetFactory factory = new EmptySetFactory();
        Resolver resolver = new JsonReader(new ReadOptions()).getResolver();
        Set<?> set = (Set<?>) factory.newInstance(Object.class, new JsonObject(), resolver);
        // Attempt to modify – must throw UnsupportedOperationException.
        set.add("illegal");
    }

    @Test(expected = NullPointerException.class)
    public void testGatherRemainingValuesNullResolver() {
        EmptySetFactory factory = new EmptySetFactory();
        factory.gatherRemainingValues(null, new JsonObject(),
                                      new ArrayList<>(), new HashSet<>());
    }

    @Test(expected = NullPointerException.class)
    public void testGatherRemainingValuesNullJsonObject() {
        EmptySetFactory factory = new EmptySetFactory();
        Resolver resolver = new JsonReader(new ReadOptions()).getResolver();
        factory.gatherRemainingValues(resolver, null,
                                      new ArrayList<>(), new HashSet<>());
    }

    @Test(expected = NullPointerException.class)
    public void testGatherRemainingValuesNullArgumentsList() {
        EmptySetFactory factory = new EmptySetFactory();
        Resolver resolver = new JsonReader(new ReadOptions()).getResolver();
        factory.gatherRemainingValues(resolver, new JsonObject(),
                                      null, new HashSet<>());
    }

    @Test(expected = NullPointerException.class)
    public void testGatherRemainingValuesNullExcludedSet() {
        EmptySetFactory factory = new EmptySetFactory();
        Resolver resolver = new JsonReader(new ReadOptions()).getResolver();
        factory.gatherRemainingValues(resolver, new JsonObject(),
                                      new ArrayList<>(), null);
    }
}
