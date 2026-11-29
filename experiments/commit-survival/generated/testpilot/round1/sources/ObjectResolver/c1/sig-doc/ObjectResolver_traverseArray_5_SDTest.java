package com.cedarsoftware.io;

import com.cedarsoftware.io.reflect.Injector;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.*;
import java.util.*;

public class ObjectResolver_traverseArray_5_SDTest {

    @Test
    public void testTraverseArray() throws Exception {
        // --- arrange ---------------------------------------------------------
        // create a simple int[] that will be the target of traversal
        int[] targetArray = new int[3]; // initially all zeros

        // build a JsonObject that mimics the JSON representation of an array
        JsonObject jsonObj = new JsonObject();
        jsonObj.put("@items", Arrays.asList(5, 10, 15)); // the values we expect to be written into the array

        // instantiate ObjectResolver via reflection (its constructor expects a JsonReader)
        Constructor<ObjectResolver> ctor = ObjectResolver.class.getDeclaredConstructor(JsonReader.class);
        ctor.setAccessible(true);
        // we can safely pass null for the JsonReader – the method under test does not use it
        ObjectResolver resolver = ctor.newInstance((Object) null);

        // inject the target array onto the resolver's internal stack so that traverseArray sees it
        Field stackField = ObjectResolver.class.getDeclaredField("stack");
        stackField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Deque<Object> stack = (Deque<Object>) stackField.get(resolver);
        if (stack == null) {
            stack = new ArrayDeque<>();
            stackField.set(resolver, stack);
        }
        stack.push(targetArray); // the array is now the current object being resolved

        // --- act -------------------------------------------------------------
        Method traverseMethod = ObjectResolver.class.getDeclaredMethod("traverseArray", JsonObject.class);
        traverseMethod.setAccessible(true);
        traverseMethod.invoke(resolver, jsonObj);

        // --- assert ----------------------------------------------------------
        assertEquals("First element should be 5", 5, targetArray[0]);
        assertEquals("Second element should be 10", 10, targetArray[1]);
        assertEquals("Third element should be 15", 15, targetArray[2]);
    }
}
