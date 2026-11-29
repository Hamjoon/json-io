package com.cedarsoftware.io;

import com.cedarsoftware.util.io.JsonObject;
import com.cedarsoftware.util.io.ReadOptions;
import com.cedarsoftware.util.io.ReferenceTracker;
import com.cedarsoftware.util.io.Converter;
import org.junit.Test;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Map;

import static org.junit.Assert.*;

public class ObjectResolver_traverseArray_5_STest {

    @Test
    public void testTraverseArray() throws Exception {
        /* ------------------------------------------------------------
         * Build a JsonObject that represents an array [1, 2]
         * ------------------------------------------------------------ */
        JsonObject arrayObj = new JsonObject();
        arrayObj.type = "array";          // type marker used by ObjectResolver
        arrayObj.id   = 1;                // unique id for the array node
        arrayObj.array = new ArrayList<>(); // list that holds child JsonObjects

        JsonObject first = new JsonObject();
        first.type = "int";
        first.id   = 2;
        first.value = 1;                 // primitive int value

        JsonObject second = new JsonObject();
        second.type = "int";
        second.id   = 3;
        second.value = 2;                // primitive int value

        arrayObj.array.add(first);
        arrayObj.array.add(second);

        /* ------------------------------------------------------------
         * Create an ObjectResolver instance.
         * The current constructor signature is
         *   ObjectResolver(ReadOptions, ReferenceTracker, Converter)
         * We do not need real instances for this test, so we pass nulls
         * via reflection to avoid compile‑time constructor mismatches.
         * ------------------------------------------------------------ */
        Constructor<ObjectResolver> ctor =
                ObjectResolver.class.getDeclaredConstructor(ReadOptions.class,
                                                            ReferenceTracker.class,
                                                            Converter.class);
        ctor.setAccessible(true);
        ObjectResolver resolver = ctor.newInstance(null, null, null);

        /* ------------------------------------------------------------
         * Invoke the protected traverseArray(JsonObject) method via reflection
         * ------------------------------------------------------------ */
        Method traverseArray = ObjectResolver.class.getDeclaredMethod("traverseArray", JsonObject.class);
        traverseArray.setAccessible(true);
        traverseArray.invoke(resolver, arrayObj);

        /* ------------------------------------------------------------
         * Verify that the resolver stored the created Java array in its
         * internal 'objects' map keyed by the JsonObject id.
         * ------------------------------------------------------------ */
        Field objectsField = ObjectResolver.class.getDeclaredField("objects");
        objectsField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Integer, Object> objects = (Map<Integer, Object>) objectsField.get(resolver);

        // The array object should be present under id = 1
        assertTrue("Resolver should contain an entry for the array id", objects.containsKey(1));

        Object storedArray = objects.get(1);
        assertTrue("Stored object should be an Object[]", storedArray instanceof Object[]);

        Object[] result = (Object[]) storedArray;
        assertEquals("Array length should be 2", 2, result.length);
        assertEquals("First element should be Integer 1", Integer.valueOf(1), result[0]);
        assertEquals("Second element should be Integer 2", Integer.valueOf(2), result[1]);
    }
}
