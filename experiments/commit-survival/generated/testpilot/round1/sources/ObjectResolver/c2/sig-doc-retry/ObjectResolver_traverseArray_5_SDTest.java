package com.cedarsoftware.io;

import com.cedarsoftware.io.reflect.Injector;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.*;

import static org.junit.Assert.*;

public class ObjectResolver_traverseArray_5_SDTest {

    @Test
    public void testTraverseArray() throws Exception {
        // ------------------------------------------------------------
        // Build a JsonObject that represents an int[] with three elements.
        // The middle element is an unresolved reference (should stay at default 0).
        // ------------------------------------------------------------
        JsonObject arrayJson = new JsonObject();
        arrayJson.put("@type", "int[]");
        arrayJson.put("@id", 1);

        JsonObject unresolvedRef = new JsonObject();
        unresolvedRef.put("@ref", 99);               // 99 is not present in the resolver's object map

        List<Object> items = new ArrayList<>();
        items.add(5);                                 // first element – primitive
        items.add(unresolvedRef);                     // second element – unresolved reference
        items.add(15);                                // third element – primitive
        arrayJson.put("@items", items);

        // ------------------------------------------------------------
        // Create an ObjectResolver instance. The constructor now expects
        // ReadOptions, ReferenceTracker and Converter.  We can safely mock
        // all three because traverseArray does not depend on them.
        // ------------------------------------------------------------
        ReadOptions mockReadOptions = Mockito.mock(ReadOptions.class);
        ReferenceTracker mockTracker = Mockito.mock(ReferenceTracker.class);
        Converter mockConverter = Mockito.mock(Converter.class);

        ObjectResolver resolver = new ObjectResolver(mockReadOptions, mockTracker, mockConverter);

        // ------------------------------------------------------------
        // Invoke the protected traverseArray method via reflection.
        // ------------------------------------------------------------
        Method traverseArray = ObjectResolver.class.getDeclaredMethod("traverseArray", JsonObject.class);
        traverseArray.setAccessible(true);
        traverseArray.invoke(resolver, arrayJson);

        // ------------------------------------------------------------
        // Extract the internal objects map to verify the created array.
        // ------------------------------------------------------------
        Field objectsField = ObjectResolver.class.getDeclaredField("objects");
        objectsField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Integer, Object> objects = (Map<Integer, Object>) objectsField.get(resolver);

        // The array should be stored under id 1.
        Object stored = objects.get(1);
        assertNotNull("Array object should be stored in resolver", stored);
        assertTrue("Stored object should be an int[]", stored instanceof int[]);

        int[] resultArray = (int[]) stored;
        assertEquals("Array length should be 3", 3, resultArray.length);
        assertArrayEquals("Array values should match expected (unresolved stays default 0)",
                new int[]{5, 0, 15}, resultArray);
    }
}
