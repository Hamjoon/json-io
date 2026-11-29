package com.cedarsoftware.io;

import com.cedarsoftware.io.reflect.Injector;
import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.Assert.*;

public class ObjectResolver_traverseArray_5_SDTest {

    @Test
    public void testTraverseArray() throws Exception {
        // --- arrange ---------------------------------------------------------
        // create a simple Integer array that will receive the values
        Integer[] targetArray = new Integer[3];

        // build a JsonObject that mimics the JSON representation of an array
        JsonObject json = new JsonObject();
        List<Object> items = new ArrayList<>();
        items.add(10);
        items.add(20);
        items.add(30);
        json.put("@items", items);               // the field used by traverseArray

        // create a minimal ObjectResolver instance via reflection
        // constructor: ObjectResolver(Object target, JsonObject jsonObj,
        //                            ObjectResolver parent, Map<String,Object> idMap,
        //                            Injector injector)
        Class<?> resolverClass = ObjectResolver.class;
        Method ctor = resolverClass.getDeclaredMethod(
                "init", Object.class, JsonObject.class, ObjectResolver.class,
                Map.class, Injector.class);
        // the real constructor is package‑private; we invoke the init method that
        // the public constructor delegates to (the same effect).
        Object resolver = resolverClass.getDeclaredConstructor().newInstance();
        ctor.setAccessible(true);
        ctor.invoke(resolver, null, json, null, new HashMap<>(), null);

        // inject the array we want to populate
        Field arrayField = resolverClass.getDeclaredField("array");
        arrayField.setAccessible(true);
        arrayField.set(resolver, targetArray);

        // tell the resolver that it is dealing with an array
        Field isArrayField = resolverClass.getDeclaredField("isArray");
        isArrayField.setAccessible(true);
        isArrayField.setBoolean(resolver, true);

        // start index at 0
        Field indexField = resolverClass.getDeclaredField("arrayIndex");
        indexField.setAccessible(true);
        indexField.setInt(resolver, 0);

        // --- act -------------------------------------------------------------
        Method traverseArray = resolverClass.getDeclaredMethod("traverseArray", JsonObject.class);
        traverseArray.setAccessible(true);
        traverseArray.invoke(resolver, json);

        // --- assert ----------------------------------------------------------
        assertEquals(Integer.valueOf(10), targetArray[0]);
        assertEquals(Integer.valueOf(20), targetArray[1]);
        assertEquals(Integer.valueOf(30), targetArray[2]);
    }
}
