package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.Resolver;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.List;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ImmutableListFactory_newInstance_1_STest {

    /**
     * Simple Resolver implementation that just returns the supplied object
     * and counts how many times {@code resolve} is invoked.
     */
    private static class CountingResolver implements Resolver {
        int resolveCalls = 0;

        @Override
        public Object resolve(Object obj) {
            resolveCalls++;
            return obj;
        }
    }

    @Test
    public void testNewInstance() throws Exception {
        // ------------------------------------------------------------
        // Arrange – create a JsonObject that represents a mutable list
        // ------------------------------------------------------------
        JsonObject jObj = new JsonObject();

        // JsonObject's fields are package‑private, so we set them via reflection.
        Field typeField = JsonObject.class.getDeclaredField("type");
        typeField.setAccessible(true);
        typeField.set(jObj, "java.util.ArrayList");

        Field valueField = JsonObject.class.getDeclaredField("value");
        valueField.setAccessible(true);
        valueField.set(jObj, Arrays.asList("first", "second"));

        // Resolver that simply returns the object it receives and records calls.
        CountingResolver resolver = new CountingResolver();

        // ------------------------------------------------------------
        // Act – invoke the factory
        // ------------------------------------------------------------
        ImmutableListFactory factory = new ImmutableListFactory();
        Object result = factory.newInstance(List.class, jObj, resolver);

        // ------------------------------------------------------------
        // Assert – result is an immutable List with the expected contents
        // ------------------------------------------------------------
        assertTrue("Result should be a List", result instanceof List);
        @SuppressWarnings("unchecked")
        List<String> list = (List<String>) result;

        // Verify list contents
        assertThat(list, contains("first", "second"));

        // Verify immutability – mutating operations must throw UnsupportedOperationException
        try {
            list.add("third");
            fail("Expected UnsupportedOperationException when adding to immutable list");
        } catch (UnsupportedOperationException expected) {
            // expected
        }

        try {
            list.remove(0);
            fail("Expected UnsupportedOperationException when removing from immutable list");
        } catch (UnsupportedOperationException expected) {
            // expected
        }

        // Verify that the resolver was called once for each element (2 times total)
        assertEquals("Resolver should have been called for each element", 2, resolver.resolveCalls);
    }
}
