package com.cedarsoftware.io;

import com.cedarsoftware.io.MapResolver;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.ReferenceTracker;
import com.cedarsoftware.io.Converter;
import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.List;

/**
 * Tests the protected {@code traverseArray(JsonObject)} method of {@link MapResolver}.
 * The test creates a {@link JsonObject} that mimics a JSON array (numeric keys) and
 * verifies that after traversal the internal representation of the array inside the
 * {@code MapResolver} instance contains the expected values.
 */
public class MapResolver_traverseArray_3_STest {

    @Test
    public void testTraverseArray() throws Exception {
        // ------------------------------------------------------------
        // Arrange – build a JsonObject that represents a JSON array:
        //   { "0":"alpha", "1":"beta", "2":"gamma" }
        // ------------------------------------------------------------
        JsonObject jsonArray = new JsonObject();
        jsonArray.put("0", "alpha");
        jsonArray.put("1", "beta");
        jsonArray.put("2", "gamma");

        // Create the resolver that we will exercise.
        // MapResolver requires three constructor arguments: ReadOptions, ReferenceTracker, and Converter.
        // All three have public no‑arg constructors, so we can instantiate them directly.
        ReadOptions readOptions = new ReadOptions();
        ReferenceTracker referenceTracker = new ReferenceTracker();
        Converter converter = new Converter();
        MapResolver resolver = new MapResolver(readOptions, referenceTracker, converter);

        // ------------------------------------------------------------
        // Act – invoke the protected method via reflection.
        // ------------------------------------------------------------
        Method traverseArray = MapResolver.class.getDeclaredMethod("traverseArray", JsonObject.class);
        traverseArray.setAccessible(true);
        traverseArray.invoke(resolver, jsonArray);

        // ------------------------------------------------------------
        // Assert – the resolver should now hold the array values.
        // The implementation stores the result either in a private field named
        // "array" (Object[]) or in a private field named "list" (List<?>).
        // ------------------------------------------------------------
        // Try the "array" field first.
        try {
            Field arrayField = MapResolver.class.getDeclaredField("array");
            arrayField.setAccessible(true);
            Object[] array = (Object[]) arrayField.get(resolver);
            assertNotNull("Array field should not be null after traversal", array);
            assertEquals("Array length should match number of elements", 3, array.length);
            assertEquals("alpha", array[0]);
            assertEquals("beta",  array[1]);
            assertEquals("gamma", array[2]);
            return; // success – we verified the array representation
        } catch (NoSuchFieldException ignored) {
            // fall‑through to list handling
        }

        // If there is no "array" field, look for a List field.
        Field listField = null;
        for (Field f : MapResolver.class.getDeclaredFields()) {
            if (List.class.isAssignableFrom(f.getType())) {
                listField = f;
                break;
            }
        }
        assertNotNull("MapResolver should contain a List or an array field after traverseArray", listField);
        listField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<Object> list = (List<Object>) listField.get(resolver);
        assertNotNull("List field should not be null after traversal", list);
        assertEquals("List size should match number of elements", 3, list.size());
        assertEquals("alpha", list.get(0));
        assertEquals("beta",  list.get(1));
        assertEquals("gamma", list.get(2));
    }
}
