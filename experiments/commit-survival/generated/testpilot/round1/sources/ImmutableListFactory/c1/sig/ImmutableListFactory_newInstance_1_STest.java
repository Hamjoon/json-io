package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.Resolver;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.Arrays;
import java.util.List;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ImmutableListFactory_newInstance_1_STest {

    @Test
    public void testNewInstance() {
        // Arrange – create a JsonObject that represents a mutable list with two elements
        JsonObject jObj = new JsonObject();
        // The type string is not used by ImmutableListFactory, but we set it to a plausible value
        jObj.type = "java.util.ArrayList";
        jObj.value = Arrays.asList("first", "second");

        // Mock a Resolver that simply returns the object it receives (no reference handling needed)
        Resolver resolver = Mockito.mock(Resolver.class);
        Mockito.when(resolver.resolve(Mockito.any())).thenAnswer(invocation -> invocation.getArgument(0));

        // Act – invoke the factory
        ImmutableListFactory factory = new ImmutableListFactory();
        Object result = factory.newInstance(List.class, jObj, resolver);

        // Assert – the result should be a List, contain the expected elements, and be immutable
        assertTrue("Result should be a List", result instanceof List);
        @SuppressWarnings("unchecked")
        List<String> list = (List<String>) result;

        // Verify contents
        assertThat(list, contains("first", "second"));

        // Verify immutability – any mutating operation must throw UnsupportedOperationException
        try {
            list.add("third");
            fail("Expected UnsupportedOperationException when adding to immutable list");
        } catch (UnsupportedOperationException expected) {
            // expected path
        }

        try {
            list.remove(0);
            fail("Expected UnsupportedOperationException when removing from immutable list");
        } catch (UnsupportedOperationException expected) {
            // expected path
        }

        // Verify that the resolver was called for each element (the factory resolves each element)
        // The resolver should have been invoked twice – once for each element in the source list
        Mockito.verify(resolver, Mockito.times(2)).resolve(Mockito.any());
    }
}
