package com.cedarsoftware.io;

import com.cedarsoftware.io.MapResolver;
import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.ReferenceTracker;
import com.cedarsoftware.io.Converter;
import org.junit.Test;

import java.lang.reflect.Type;
import java.util.*;

import static org.junit.Assert.*;

public class MapResolver_resolveArray_5_SBTest {

    @Test
    public void testResolveArray() {
        // MapResolver now requires three constructor arguments.  The resolveArray
        // implementation does not depend on any of these objects for the scenarios
        // exercised in this test, so we can safely pass default / null instances.
        MapResolver resolver = new MapResolver(new ReadOptions(), null, null);

        // common list used for all scenarios
        List<Object> source = Arrays.asList("one", "two", 3);

        // ---------- 1. suggestedType == null ----------
        Object resultNull = resolver.resolveArray(null, source);
        assertTrue("When suggestedType is null we expect a plain Object[]", resultNull instanceof Object[]);
        assertArrayEquals("Array contents must match the source list", source.toArray(), (Object[]) resultNull);

        // ---------- 2. suggestedType raw type is Object ----------
        Type objectType = Object.class;
        Object resultObject = resolver.resolveArray(objectType, source);
        assertTrue("When suggestedType is Object we expect a plain Object[]", resultObject instanceof Object[]);
        assertArrayEquals("Array contents must match the source list", source.toArray(), (Object[]) resultObject);

        // ---------- 3. suggestedType is a Collection (List) ----------
        Type listType = List.class; // raw type is assignable from Collection
        Object resultList = resolver.resolveArray(listType, source);
        assertTrue("When suggestedType is a Collection we expect a JsonObject", resultList instanceof JsonObject);
        JsonObject jsonList = (JsonObject) resultList;
        assertEquals("JsonObject must store the exact suggested type", listType, jsonList.getType());

        // target should be a Collection instance (e.g., ArrayList)
        assertTrue("Target should be a Collection", jsonList.getTarget() instanceof Collection);
        Collection<?> targetCollection = (Collection<?>) jsonList.getTarget();
        assertEquals("Target collection size must match source list size", source.size(), targetCollection.size());
        assertArrayEquals("Target collection items must match source list", source.toArray(), targetCollection.toArray());

        // items array stored inside JsonObject must match source list
        assertArrayEquals("JsonObject items must match source list", source.toArray(), jsonList.getItems());

        // ---------- 4. suggestedType is an array type ----------
        Type arrayType = String[].class;
        // use a list of Strings for clarity
        List<Object> stringList = Arrays.asList("alpha", "beta", "gamma");
        Object resultArray = resolver.resolveArray(arrayType, stringList);
        assertTrue("When suggestedType is an array we expect a JsonObject", resultArray instanceof JsonObject);
        JsonObject jsonArray = (JsonObject) resultArray;
        assertEquals("JsonObject must store the exact suggested array type", arrayType, jsonArray.getType());

        // target should be an array of the correct component type and length
        assertTrue("Target should be an array", jsonArray.getTarget().getClass().isArray());
        Object targetArray = jsonArray.getTarget();
        assertEquals("Target array length must match source list size", stringList.size(),
                java.lang.reflect.Array.getLength(targetArray));
        // verify each element
        for (int i = 0; i < stringList.size(); i++) {
            Object expected = stringList.get(i);
            Object actual = java.lang.reflect.Array.get(targetArray, i);
            assertEquals("Array element at index " + i + " must match source", expected, actual);
        }

        // items array stored inside JsonObject must match source list
        assertArrayEquals("JsonObject items must match source list", stringList.toArray(), jsonArray.getItems());
    }
}
