package com.cedarsoftware.io;

import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Array;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

public class ObjectResolver_traverseArray_5_SDTest {

    @Test
    public void testTraverseArray() throws Exception {
        // ----- Arrange -------------------------------------------------------
        // Mock the dependencies required by the ObjectResolver constructor.
        ReadOptions mockReadOptions = Mockito.mock(ReadOptions.class);
        ReferenceTracker mockReferenceTracker = Mockito.mock(ReferenceTracker.class);
        Converter mockConverter = Mockito.mock(Converter.class);

        // Create the resolver instance.
        ObjectResolver resolver = new ObjectResolver(mockReadOptions, mockReferenceTracker, mockConverter);

        // Prepare a target int[] array of length 3.
        int[] targetArray = new int[3];

        // Use reflection to set the private fields that traverseArray relies on.
        // _target – the array we are populating.
        Field targetField = ObjectResolver.class.getDeclaredField("_target");
        targetField.setAccessible(true);
        targetField.set(resolver, targetArray);

        // _type – the component type of the array (int[] class).
        Field typeField = ObjectResolver.class.getDeclaredField("_type");
        typeField.setAccessible(true);
        typeField.set(resolver, int[].class);

        // _unresolved – list that will collect unresolved references.
        Field unresolvedField = ObjectResolver.class.getDeclaredField("_unresolved");
        unresolvedField.setAccessible(true);
        List<Object> unresolvedList = new ArrayList<>();
        unresolvedField.set(resolver, unresolvedList);

        // Build a JsonObject that represents the JSON array.
        // The @items field holds the elements; we include a normal value,
        // an unresolved reference (a JsonObject with "@ref"), and another normal value.
        JsonObject jsonArray = new JsonObject();
        List<Object> items = new ArrayList<>();

        // First element – a simple integer.
        items.add(1);

        // Second element – an unresolved reference.
        JsonObject refObj = new JsonObject();
        refObj.put("@ref", 999); // 999 is an arbitrary reference id that will be unresolved.
        items.add(refObj);

        // Third element – another simple integer.
        items.add(3);

        jsonArray.put("@items", items);

        // ----- Act -----------------------------------------------------------
        // Invoke the protected traverseArray method via reflection.
        Method traverseArray = ObjectResolver.class.getDeclaredMethod("traverseArray", JsonObject.class);
        traverseArray.setAccessible(true);
        traverseArray.invoke(resolver, jsonArray);

        // ----- Assert --------------------------------------------------------
        // Verify that the normal values were written into the array.
        assertEquals(1, Array.getInt(targetArray, 0));
        // The unresolved slot should remain the default int value (0).
        assertEquals(0, Array.getInt(targetArray, 1));
        assertEquals(3, Array.getInt(targetArray, 2));

        // Verify that an unresolved reference was recorded.
        assertEquals(1, unresolvedList.size());
        // The unresolved entry should be a JsonObject containing the "@ref" we supplied.
        Object unresolvedEntry = unresolvedList.get(0);
        assertTrue(unresolvedEntry instanceof JsonObject);
        assertEquals(999, ((JsonObject) unresolvedEntry).get("@ref"));
    }
}
