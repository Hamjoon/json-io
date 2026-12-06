package com.cedarsoftware.io;

import com.cedarsoftware.io.reflect.Injector;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;
import java.lang.reflect.*;

public class ObjectResolver_traverseCollection_4_SDTest {

    @Test
    public void testTraverseCollection() throws Exception {
        // ------------------------------------------------------------
        // Build a JsonObject that represents a simple ArrayList<Integer>
        // ------------------------------------------------------------
        JsonObject json = new JsonObject();
        json.put("$type", "java.util.ArrayList");   // type to instantiate
        json.put("$id", 1);                         // object id used by the resolver
        // the "$values" entry is the collection of elements to be added
        List<Integer> values = Arrays.asList(10, 20, 30);
        json.put("$values", values);

        // ------------------------------------------------------------
        // Create an ObjectResolver instance (no‑arg constructor is private,
        // we make it accessible via reflection)
        // ------------------------------------------------------------
        Constructor<ObjectResolver> ctor = ObjectResolver.class.getDeclaredConstructor();
        ctor.setAccessible(true);
        ObjectResolver resolver = ctor.newInstance();

        // ------------------------------------------------------------
        // Invoke the protected traverseCollection method via reflection
        // ------------------------------------------------------------
        Method traverse = ObjectResolver.class.getDeclaredMethod("traverseCollection", JsonObject.class);
        traverse.setAccessible(true);
        traverse.invoke(resolver, json);

        // ------------------------------------------------------------
        // Retrieve the internal objects map to obtain the created collection
        // ------------------------------------------------------------
        Field objectsField = ObjectResolver.class.getDeclaredField("objects");
        objectsField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Integer, Object> objects = (Map<Integer, Object>) objectsField.get(resolver);

        Object result = objects.get(1);
        assertNotNull("Resolver should have stored the collection under id 1", result);
        assertTrue("Result should be a Collection", result instanceof Collection);

        @SuppressWarnings("unchecked")
        Collection<Integer> collection = (Collection<Integer>) result;
        // Verify that the collection is an ArrayList (the concrete type requested)
        assertEquals("Collection class should be ArrayList", ArrayList.class, collection.getClass());

        // Verify that all values were added in the correct order
        List<Integer> expected = Arrays.asList(10, 20, 30);
        assertEquals("Collection should contain the expected elements", expected, new ArrayList<>(collection));
    }
}
