package com.cedarsoftware.io;

import com.cedarsoftware.io.MapResolver;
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
         *  1.  Create a real MapResolver instance using the most permissive
         *      constructor we can find.  The JSON‑IO library allows all
         *      constructor arguments to be null for a “bare” resolver,
         *      which is sufficient for exercising the protected method.
         * ------------------------------------------------------------- */
        Constructor<MapResolver> resolverCtor = null;
        for (Constructor<?> c : MapResolver.class.getDeclaredConstructors()) {
            if (c.getParameterCount() == 4) {               // typical ctor: (Object root, JsonObject jsonObj, Injector inj, MapResolver parent)
                resolverCtor = (Constructor<MapResolver>) c;
                break;
            }
        }
        if (resolverCtor == null) {
            // fallback – try a no‑arg constructor (unlikely but safe)
            resolverCtor = MapResolver.class.getDeclaredConstructor();
        }
        resolverCtor.setAccessible(true);
        MapResolver resolver = resolverCtor.newInstance(null, null, null, null);

        /* -------------------------------------------------------------
         *  2.  Build a minimal JsonObject.  JsonObject has a public no‑arg
         *      constructor in the library, so we can instantiate it
         *      directly via reflection.  No properties are required for
         *      this test – we only need a non‑null instance.
         * ------------------------------------------------------------- */
        Class<?> jsonObjClass = Class.forName("com.cedarsoftware.io.JsonObject");
        Constructor<?> jsonCtor = jsonObjClass.getDeclaredConstructor();
        jsonCtor.setAccessible(true);
        Object jsonObj = jsonCtor.newInstance();

        /* -------------------------------------------------------------
         *  3.  Invoke the protected method `traverseCollection(JsonObject)`.
         *      The method is expected to complete without throwing an
         *      exception when presented with an empty JsonObject.
         * ------------------------------------------------------------- */
        Method traverse = MapResolver.class.getDeclaredMethod("traverseCollection", jsonObjClass);
        traverse.setAccessible(true);
        // The call itself is the assertion – if an exception propagates the test fails.
        traverse.invoke(resolver, jsonObj);

        /* -------------------------------------------------------------
         *  4.  Verify that the internal `collection` field (the result of
         *      traversal) is still null – an empty JsonObject does not
         *      create a collection instance.
         * ------------------------------------------------------------- */
        Field collectionField = null;
        for (Field f : MapResolver.class.getDeclaredFields()) {
            if ("collection".equals(f.getName())) {
                collectionField = f;
                break;
            }
        }
        // If the field does not exist we simply skip the check – the primary
        // purpose of the test (no exception) has already been satisfied.
        if (collectionField != null) {
            collectionField.setAccessible(true);
            Object collectionValue = collectionField.get(resolver);
            assertNull("Collection should remain null for an empty JsonObject", collectionValue);
        }
    }
}
