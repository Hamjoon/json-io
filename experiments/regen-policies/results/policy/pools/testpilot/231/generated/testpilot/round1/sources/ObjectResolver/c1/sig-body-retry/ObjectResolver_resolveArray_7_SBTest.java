package com.cedarsoftware.io;

import com.cedarsoftware.io.ObjectResolver;
import com.cedarsoftware.io.reflect.Injector;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Tests for {@link ObjectResolver#resolveArray(java.lang.reflect.Type, java.util.List)}.
 */
public class ObjectResolver_resolveArray_7_SBTest {

    /**
     * Subclass that makes the protected {@code resolveArray} method public for testing
     * and overrides {@code createInstance} so we can control the collection instance
     * created for collection‑type suggestions.
     *
     * {@link ObjectResolver} does not have a no‑arg constructor; it requires
     * {@code ReadOptions}, {@code ReferenceTracker} and {@code Converter}.  For the
     * purpose of this test we can safely pass {@code null} for each because the
     * {@code resolveArray} logic exercised here does not depend on those fields.
     */
    private static class TestResolver extends ObjectResolver {
        public TestResolver() {
            super(null, null, null);   // satisfy the required constructor
        }

        public Object callResolveArray(Type suggestedType, List<Object> list) {
            return super.resolveArray(suggestedType, list);
        }

        @Override
        protected Object createInstance(JsonObject jsonObject) {
            // Return a concrete, mutable collection that we can later inspect.
            return new ArrayList<>();
        }
    }

    @Test
    public void testResolveArray() {
        TestResolver resolver = new TestResolver();

        // --------------------------------------------------------------------
        // 1. When the suggested type is null (or Object), the method should
        //    return a plain Object[] containing the list elements.
        // --------------------------------------------------------------------
        List<Object> simpleList = Arrays.asList("alpha", "beta");
        Object nullResult = resolver.callResolveArray(null, simpleList);
        assertTrue("Result should be an Object[] when suggested type is null", nullResult instanceof Object[]);
        assertArrayEquals("Array contents must match the original list",
                new Object[]{"alpha", "beta"},
                (Object[]) nullResult);

        // --------------------------------------------------------------------
        // 2. When the suggested type is a Collection (e.g., List.class) the
        //    method should return a JsonObject whose target is a collection
        //    instance created via createInstance, and whose items array holds
        //    the list elements.
        // --------------------------------------------------------------------
        List<Object> collectionList = Arrays.asList(1, 2, 3);
        Object collectionResult = resolver.callResolveArray(List.class, collectionList);
        assertTrue("Result should be a JsonObject for collection types", collectionResult instanceof JsonObject);

        JsonObject json = (JsonObject) collectionResult;

        // Verify that the stored type is exactly the suggested type.
        assertEquals("JsonObject type must be the suggested type", List.class, json.getType());

        // Verify that the target is the collection instance we supplied via createInstance.
        assertTrue("JsonObject target must be an ArrayList created by the overridden createInstance",
                json.getTarget() instanceof ArrayList);

        // Verify that the items array matches the original list.
        assertArrayEquals("JsonObject items must contain the original list elements",
                new Object[]{1, 2, 3},
                json.getItems());
    }
}
