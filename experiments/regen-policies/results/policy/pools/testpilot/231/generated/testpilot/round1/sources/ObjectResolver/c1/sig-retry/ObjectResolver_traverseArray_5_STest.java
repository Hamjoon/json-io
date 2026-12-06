package com.cedarsoftware.io;

import com.cedarsoftware.io.reflect.Injector;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;

/**
 * Tests for the protected {@code ObjectResolver.traverseArray(JsonObject)} method.
 */
public class ObjectResolver_traverseArray_5_STest {

    @Test
    public void testTraverseArray() throws Exception {
        // ------------------------------------------------------------
        // Arrange – create the collaborators required by the ObjectResolver ctor.
        // ------------------------------------------------------------
        ReadOptions   mockReadOptions   = Mockito.mock(ReadOptions.class);
        ReferenceTracker mockTracker    = Mockito.mock(ReferenceTracker.class);
        Converter     mockConverter    = Mockito.mock(Converter.class);

        // The constructor we need to call is:
        //   ObjectResolver(ReadOptions, ReferenceTracker, Converter)
        ObjectResolver resolver = new ObjectResolver(mockReadOptions, mockTracker, mockConverter);

        // ------------------------------------------------------------
        // Build a JsonObject that represents the JSON array [1,2,3].
        // JsonObject fields are package‑private, so we set them via reflection.
        // ------------------------------------------------------------
        JsonObject arrayObj = new JsonObject();

        // set the type to "array"
        Field typeField = JsonObject.class.getDeclaredField("type");
        typeField.setAccessible(true);
        typeField.set(arrayObj, "array");

        // create element JsonObjects (primitive values)
        List<JsonObject> elementList = new ArrayList<>();
        Field valueField = JsonObject.class.getDeclaredField("value");
        valueField.setAccessible(true);
        Field elemTypeField = JsonObject.class.getDeclaredField("type");
        elemTypeField.setAccessible(true);

        for (int i = 1; i <= 3; i++) {
            JsonObject elem = new JsonObject();
            elemTypeField.set(elem, "primitive");
            valueField.set(elem, i);
            elementList.add(elem);
        }

        // assign the element list to the array field
        Field arrayField = JsonObject.class.getDeclaredField("array");
        arrayField.setAccessible(true);
        arrayField.set(arrayObj, elementList);

        // ------------------------------------------------------------
        // Act – invoke the protected traverseArray method via reflection.
        // ------------------------------------------------------------
        Method traverseArray = ObjectResolver.class.getDeclaredMethod("traverseArray", JsonObject.class);
        traverseArray.setAccessible(true);
        traverseArray.invoke(resolver, arrayObj);

        // ------------------------------------------------------------
        // Assert – the resolver should have built a List<Integer> containing
        // the three values and placed it on its internal arrayStack.
        // ------------------------------------------------------------
        Field stackField = ObjectResolver.class.getDeclaredField("arrayStack");
        stackField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<Object> arrayStack = (List<Object>) stackField.get(resolver);

        // exactly one array should have been pushed onto the stack
        assertEquals("arrayStack should contain a single built array", 1, arrayStack.size());

        Object builtArray = arrayStack.get(0);
        assertTrue("Built object should be a List", builtArray instanceof List);

        @SuppressWarnings("unchecked")
        List<Integer> result = (List<Integer>) builtArray;
        assertThat("Resulting list should match the original JSON array", result, Matchers.contains(1, 2, 3));
    }
}
