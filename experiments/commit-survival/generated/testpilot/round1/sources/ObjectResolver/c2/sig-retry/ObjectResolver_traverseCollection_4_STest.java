package com.cedarsoftware.io;

import com.cedarsoftware.io.reflect.Injector;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.hamcrest.collection.IsMapWithSize.aMapWithSize;

import java.lang.reflect.Field;
import java.util.List;
import java.util.Map;
import java.util.ArrayList;

/**
 * Tests the protected {@code traverseCollection(JsonObject)} method of {@link ObjectResolver}.
 * The test creates a synthetic {@code JsonObject} that represents a JSON‑encoded collection,
 * invokes the method via reflection and then verifies that the internal object map of the
 * resolver contains the correctly materialised Java {@code List}.
 */
public class ObjectResolver_traverseCollection_4_STest {

    @Test
    public void testTraverseCollection() throws Exception {
        // --------------------------------------------------------------------
        // 1. Build a JsonObject that mimics the JSON representation of a collection.
        // --------------------------------------------------------------------
        JsonObject json = new JsonObject();
        // The "$id" field is the identifier used by the resolver to store the object.
        json.put("$id", 1);
        // The "$type" field tells the resolver which concrete collection class to instantiate.
        json.put("$type", "java.util.ArrayList");
        // The "$values" field holds the elements of the collection.
        List<Object> values = new ArrayList<>();
        values.add("alpha");
        values.add("beta");
        json.put("$values", values);

        // --------------------------------------------------------------------
        // 2. Create an ObjectResolver instance.
        //    The public constructor of ObjectResolver takes three arguments
        //    (ObjectReader, Injector, JsonReader).  For this unit test we can
        //    safely pass {@code null} because the method under test does not
        //    depend on those collaborators.
        // --------------------------------------------------------------------
        ObjectResolver resolver = new ObjectResolver(null, null, null);

        // --------------------------------------------------------------------
        // 3. Invoke the protected method via reflection.
        // --------------------------------------------------------------------
        java.lang.reflect.Method traverseMethod = ObjectResolver.class
                .getDeclaredMethod("traverseCollection", JsonObject.class);
        traverseMethod.setAccessible(true);
        traverseMethod.invoke(resolver, json);

        // --------------------------------------------------------------------
        // 4. Inspect the resolver's internal object map to verify the result.
        //    The map is a private field named "objects".  It maps the "$id"
        //    value to the materialised Java object.
        // --------------------------------------------------------------------
        Field objectsField = ObjectResolver.class.getDeclaredField("objects");
        objectsField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Integer, Object> objects = (Map<Integer, Object>) objectsField.get(resolver);

        // The map must contain exactly one entry with key 1.
        assertThat(objects, aMapWithSize(1));
        assertTrue(objects.containsKey(1));

        // The stored object must be a List containing the two strings we added.
        Object stored = objects.get(1);
        assertTrue(stored instanceof List);
        @SuppressWarnings("unchecked")
        List<Object> list = (List<Object>) stored;
        assertThat(list, contains("alpha", "beta"));
    }
}
