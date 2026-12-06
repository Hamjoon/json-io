package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.Resolver;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.containsInAnyOrder;

public class ImmutableSetFactory_newInstance_1_STest {

    @Test
    public void testNewInstance() {
        // Arrange – mock a JsonObject that contains a "$values" entry
        JsonObject jsonObject = Mockito.mock(JsonObject.class);
        List<Object> values = new ArrayList<>();
        values.add("alpha");
        values.add("beta");
        Mockito.when(jsonObject.get("$values")).thenReturn(values);

        // Arrange – mock a Resolver that simply returns the supplied object
        Resolver resolver = Mockito.mock(Resolver.class);
        Mockito.when(resolver.resolve(Mockito.any())).thenAnswer(i -> i.getArgument(0));

        // Act – invoke the factory
        ImmutableSetFactory factory = new ImmutableSetFactory();
        Object result = factory.newInstance(Set.class, jsonObject, resolver);

        // Assert – result is a Set containing the expected elements
        assertTrue("Result should be a Set", result instanceof Set);
        @SuppressWarnings("unchecked")
        Set<Object> resultSet = (Set<Object>) result;
        assertThat(resultSet, containsInAnyOrder("alpha", "beta"));
        assertEquals(2, resultSet.size());

        // Assert – the Set is immutable (add should throw UnsupportedOperationException)
        try {
            resultSet.add("gamma");
            fail("Expected UnsupportedOperationException when adding to immutable set");
        } catch (UnsupportedOperationException expected) {
            // expected behaviour
        }
    }
}
