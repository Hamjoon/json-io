package com.cedarsoftware.io;

import com.cedarsoftware.io.ObjectResolver;
import com.cedarsoftware.io.reflect.Injector;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.lang.reflect.Array;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

/**
 * Tests for {@link ObjectResolver#resolveArray(java.lang.reflect.Type, java.util.List)}.
 */
public class ObjectResolver_resolveArray_7_SBTest {

    /**
     * Helper subclass that makes the protected {@code resolveArray} method visible.
     * It supplies the required constructor arguments to {@link ObjectResolver}
     * using Mockito mocks.
     */
    private static class TestResolver extends ObjectResolver {
        TestResolver() {
            super(
                Mockito.mock(ReadOptions.class),
                Mockito.mock(ReferenceTracker.class),
                Mockito.mock(Converter.class)
            );
        }

        public Object callResolveArray(Type suggestedType, List<Object> list) {
            return super.resolveArray(suggestedType, list);
        }
    }

    @Test
    public void testResolveArray() {
        // Prepare a simple list of objects.
        List<Object> source = new ArrayList<>();
        source.add("first");
        source.add("second");

        TestResolver resolver = new TestResolver();

        // -----------------------------------------------------------------
        // 1. When suggestedType is null we expect a plain Object[] array.
        // -----------------------------------------------------------------
        Object resultNull = resolver.callResolveArray(null, source);
        assertTrue("Result should be an Object[] when suggested type is null", resultNull instanceof Object[]);
        assertArrayEquals("Array contents must match the source list", source.toArray(), (Object[]) resultNull);

        // -----------------------------------------------------------------
        // 2. When suggestedType is an array class (e.g., String[].class) we expect a JsonObject
        //    whose target is an array of that component type and whose items match the source.
        // -----------------------------------------------------------------
        Type arrayType = String[].class;
        Object resultArray = resolver.callResolveArray(arrayType, source);
        assertTrue("Result should be a JsonObject for an array type", resultArray instanceof JsonObject);
        JsonObject jsonArray = (JsonObject) resultArray;

        // Verify that the stored type matches the suggested type.
        assertEquals("JsonObject should store the suggested type", arrayType, jsonArray.getType());

        // Verify that the target is a String[] of the correct length.
        Object targetArray = jsonArray.getTarget();
        assertTrue("Target should be an array", targetArray.getClass().isArray());
        assertEquals("Target array component type should be String", String.class, targetArray.getClass().getComponentType());
        assertEquals("Target array length should match source size", source.size(), Array.getLength(targetArray));

        // Verify that the items stored in the JsonObject match the source list.
        Object[] items = jsonArray.getItems();
        assertArrayEquals("Items stored in JsonObject must match source list", source.toArray(), items);

        // -----------------------------------------------------------------
        // 3. When suggestedType is a Collection interface (e.g., List.class) we expect a JsonObject
        //    whose target is a concrete Collection instance and whose items match the source.
        // -----------------------------------------------------------------
        Type collectionType = List.class;
        Object resultCollection = resolver.callResolveArray(collectionType, source);
        assertTrue("Result should be a JsonObject for a collection type", resultCollection instanceof JsonObject);
        JsonObject jsonColl = (JsonObject) resultCollection;

        // Verify stored type.
        assertEquals("JsonObject should store the collection type", collectionType, jsonColl.getType());

        // Verify that the target is a Collection (concrete implementation created by ObjectResolver).
        Object targetColl = jsonColl.getTarget();
        assertTrue("Target should be a Collection", targetColl instanceof Collection);
        assertEquals("Target collection size should match source size", source.size(), ((Collection<?>) targetColl).size());

        // Verify items.
        Object[] collItems = jsonColl.getItems();
        assertArrayEquals("Items stored in JsonObject for collection must match source list", source.toArray(), collItems);
    }
}
