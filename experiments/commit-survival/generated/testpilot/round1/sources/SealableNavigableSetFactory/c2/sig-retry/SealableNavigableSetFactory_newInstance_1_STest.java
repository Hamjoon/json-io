package com.cedarsoftware.io.factory;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.Resolver;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.*;

public class SealableNavigableSetFactory_newInstance_1_STest {

    @Test
    public void testNewInstance() {
        // ----- arrange -------------------------------------------------------
        JsonObject jObj = new JsonObject();
        List<Integer> values = Arrays.asList(5, 2, 9);
        // The JSON‑IO library stores collection elements under the key "values"
        // (the factory expects this key, not "value").
        jObj.put("values", values);

        // Resolver is not used by the factory for plain values, but we provide a mock
        Resolver resolver = Mockito.mock(Resolver.class);

        SealableNavigableSetFactory factory = new SealableNavigableSetFactory();

        // ----- act -----------------------------------------------------------
        Object result = factory.newInstance(NavigableSet.class, jObj, resolver);

        // ----- assert --------------------------------------------------------
        assertTrue("Result should be a NavigableSet", result instanceof NavigableSet);
        @SuppressWarnings("unchecked")
        NavigableSet<Integer> set = (NavigableSet<Integer>) result;

        // The set must contain the same elements, sorted in natural order
        assertEquals("Set size should match input list size", 3, set.size());
        assertThat("Elements must be sorted", set, Matchers.contains(2, 5, 9));

        // The set returned by the factory is expected to be sealed (unmodifiable)
        try {
            set.add(1);
            fail("Adding to a sealed NavigableSet should throw UnsupportedOperationException");
        } catch (UnsupportedOperationException expected) {
            // expected behaviour
        }
    }
}
