package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.Resolver;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.List;

import static org.junit.Assert.*;

public class ImmutableListFactory_newInstance_1_STest {

    @Test
    public void testNewInstance() {
        // Arrange – create the factory and mock collaborators
        ImmutableListFactory factory = new ImmutableListFactory();

        // JsonObject does not have a getArray method; use the generic get(...) instead.
        JsonObject mockJson = Mockito.mock(JsonObject.class);
        Object[] rawValues = new Object[] {"a", "b"};
        Mockito.when(mockJson.get("$values")).thenReturn(rawValues);

        // Resolver in json‑io works with Object arguments.  Use a mock that expects those calls.
        Resolver mockResolver = Mockito.mock(Resolver.class);
        Mockito.when(mockResolver.resolve("a", null)).thenReturn("A");
        Mockito.when(mockResolver.resolve("b", null)).thenReturn("B");

        // Act – invoke the method under test
        Object result = factory.newInstance(List.class, mockJson, mockResolver);

        // Assert – the result should be an immutable List containing the resolved values
        assertTrue("Result should be a List", result instanceof List);
        @SuppressWarnings("unchecked")
        List<Object> list = (List<Object>) result;

        assertEquals("List should contain two elements", 2, list.size());
        assertEquals("First element should be resolved to 'A'", "A", list.get(0));
        assertEquals("Second element should be resolved to 'B'", "B", list.get(1));

        // The list must be immutable – any mutating operation should throw UnsupportedOperationException
        try {
            list.add("C");
            fail("Expected UnsupportedOperationException when adding to immutable list");
        } catch (UnsupportedOperationException ignored) {
            // expected behaviour
        }

        // Verify that the resolver was invoked exactly once for each raw value
        Mockito.verify(mockResolver).resolve("a", null);
        Mockito.verify(mockResolver).resolve("b", null);
        Mockito.verifyNoMoreInteractions(mockResolver);
    }
}
