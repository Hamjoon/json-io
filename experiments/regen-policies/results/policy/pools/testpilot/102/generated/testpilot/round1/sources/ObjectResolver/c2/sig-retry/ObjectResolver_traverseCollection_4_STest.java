package com.cedarsoftware.io;

import com.cedarsoftware.io.ObjectResolver;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import java.lang.reflect.*;
import java.util.*;

public class ObjectResolver_traverseCollection_4_STest {

    @Test
    public void testTraverseCollection() throws Exception {
        // ------------------------------------------------------------
        // Build a JsonObject that represents a simple ArrayList with two items
        // ------------------------------------------------------------
        JsonObject json = new JsonObject();
        json.put("$type", "java.util.ArrayList");   // type information
        json.put("$id", 1);                         // object id used by the resolver
        List<Object> values = new ArrayList<>();
        values.add("hello");                        // a String element
        values.add(42);                             // an Integer element
        json.put("$values", values);                // the collection payload

        // ------------------------------------------------------------
        // Create an ObjectResolver instance via reflection (no‑arg ctor)
        // ------------------------------------------------------------
        Constructor<ObjectResolver> ctor = ObjectResolver.class.getDeclaredConstructor();
        ctor.setAccessible(true);
        ObjectResolver resolver = ctor.newInstance();

        // ------------------------------------------------------------
        // Initialise the private 'objects' map that the resolver uses to
        // store the materialised objects (id → instance)
        // ------------------------------------------------------------
        Field objectsField = ObjectResolver.class.getDeclaredField("objects");
        objectsField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Integer, Object> objectsMap = new HashMap<>();
        objectsField.set(resolver, objectsMap);

        // ------------------------------------------------------------
        // Invoke the protected traverseCollection(JsonObject) method
        // ------------------------------------------------------------
        Method traverse = ObjectResolver.class.getDeclaredMethod("traverseCollection", JsonObject.class);
        traverse.setAccessible(true);
        traverse.invoke(resolver, json);

        // ------------------------------------------------------------
        // Verify that the collection has been created and stored correctly
        // ------------------------------------------------------------
        Object resolved = objectsMap.get(1);
        assertNotNull("Resolved object should be stored in the objects map", resolved);
        assertTrue("Resolved object should be an ArrayList", resolved instanceof ArrayList);
        @SuppressWarnings("unchecked")
        ArrayList<Object> list = (ArrayList<Object>) resolved;
        assertEquals("List should contain exactly two elements", 2, list.size());
        assertThat(list, Matchers.contains("hello", 42));
    }
}
