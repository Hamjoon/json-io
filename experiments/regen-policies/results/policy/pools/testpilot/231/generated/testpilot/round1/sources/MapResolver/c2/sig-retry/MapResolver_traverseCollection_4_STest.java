package com.cedarsoftware.io;

import com.cedarsoftware.io.reflect.Injector;
import org.junit.Test;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;

import static org.junit.Assert.*;

public class MapResolver_traverseCollection_4_STest {

    @Test
    public void testTraverseCollection() throws Exception {
        /* -------------------------------------------------------------
         * 1.  Obtain *any* constructor of MapResolver (the class does not
         *     expose a public no‑arg constructor).  We will invoke the
         *     first declared constructor we find, supplying a matching
         *     number of null arguments – the resolver does not need real
         *     values for this test.
         * ------------------------------------------------------------- */
        Constructor<?>[] ctors = MapResolver.class.getDeclaredConstructors();
        assertTrue("MapResolver must have at least one constructor", ctors.length > 0);
        Constructor<?> resolverCtor = ctors[0];
        resolverCtor.setAccessible(true);
        Object[] resolverArgs = new Object[resolverCtor.getParameterCount()]; // all nulls
        MapResolver resolver = (MapResolver) resolverCtor.newInstance(resolverArgs);

        /* -------------------------------------------------------------
         * 2.  Create a minimal JsonObject instance.  JsonObject has a
         *     public no‑arg constructor, but it may be package‑private,
         *     therefore we instantiate it via reflection.
         * ------------------------------------------------------------- */
        Class<?> jsonObjClass = Class.forName("com.cedarsoftware.io.JsonObject");
        Constructor<?> jsonCtor = jsonObjClass.getDeclaredConstructor();
        jsonCtor.setAccessible(true);
        Object jsonObj = jsonCtor.newInstance();

        /* -------------------------------------------------------------
         * 3.  Invoke the protected method `traverseCollection(JsonObject)`.
         *    The method should complete without throwing an exception
         *    when given an empty JsonObject.
         * ------------------------------------------------------------- */
        Method traverse = MapResolver.class.getDeclaredMethod("traverseCollection", jsonObjClass);
        traverse.setAccessible(true);
        traverse.invoke(resolver, jsonObj);   // no exception = success

        /* -------------------------------------------------------------
         * 4.  Verify that the internal `collection` field is still null.
         *    An empty JsonObject does not cause a collection to be
         *    created during traversal.
         * ------------------------------------------------------------- */
        Field collectionField = null;
        for (Field f : MapResolver.class.getDeclaredFields()) {
            if ("collection".equals(f.getName())) {
                collectionField = f;
                break;
            }
        }
        if (collectionField != null) {
            collectionField.setAccessible(true);
            Object collectionValue = collectionField.get(resolver);
            assertNull("Collection should remain null for an empty JsonObject", collectionValue);
        }
    }
}
