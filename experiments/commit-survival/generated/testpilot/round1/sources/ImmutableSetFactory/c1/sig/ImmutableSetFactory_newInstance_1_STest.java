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

public class ImmutableSetFactory_newInstance_1_STest {

    @Test
    public void testNewInstance() {
        // Arrange – build a JsonObject that mimics the JSON‑IO representation of a Set
        JsonObject jObj = new JsonObject();
        List<Integer> values = Arrays.asList(10, 20, 30);
        jObj.put("$values", values);               // json‑io stores collection elements under "$values"

        Resolver resolver = Mockito.mock(Resolver.class); // not used by the factory for this test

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
