package com.cedarsoftware.io;

import com.cedarsoftware.io.ObjectResolver;
import com.cedarsoftware.io.reflect.Injector;
import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.*;

import static org.junit.Assert.*;

public class ObjectResolver_traverseCollection_4_SDTest {

    @Test
    public void testTraverseCollection() throws Exception {
        // --------------------------------------------------------------------
        // Prepare a JsonObject that represents a List with three integer values.
        // The json‑io format for collections uses "$type" and "$values".
        // --------------------------------------------------------------------
        JsonObject listJson = new JsonObject();
        listJson.put("$type", "java.util.ArrayList");
        listJson.put("$values", Arrays.asList(1, 2, 3));

        // --------------------------------------------------------------------
        // Prepare a JsonObject that represents a Set with two string values.
        // --------------------------------------------------------------------
        JsonObject setJson = new JsonObject();
        setJson.put("$type", "java.util.HashSet");
        setJson.put("$values", Arrays.asList("a", "b"));

        // --------------------------------------------------------------------
        // Create an ObjectResolver instance.  The constructor requires a
        // JsonReader, JsonWriter, a reference map and an Injector.  For this
        // unit test the reader/writer are not used, so we pass null.
        // --------------------------------------------------------------------
        ObjectResolver resolver = new ObjectResolver(
                null,                     // JsonReader (unused)
                null,                     // JsonWriter (unused)
                new HashMap<Integer, Object>(), // reference map
                // Injector has no no‑arg constructor; use the simplest constructor
                // with all parameters set to null/false.
                new Injector(null, null, null, false)
        );

        // --------------------------------------------------------------------
        // Use reflection to make the protected method accessible.
        // --------------------------------------------------------------------
        Method traverse = ObjectResolver.class.getDeclaredMethod(
                "traverseCollection", JsonObject.class);
        traverse.setAccessible(true);

        // --------------------------------------------------------------------
        // Invoke the method for the List representation.
        // --------------------------------------------------------------------
        traverse.invoke(resolver, listJson);

        // --------------------------------------------------------------------
        // Retrieve the private 'collection' field that traverseCollection
        // populates.
        // --------------------------------------------------------------------
        Field collField = ObjectResolver.class.getDeclaredField("collection");
        collField.setAccessible(true);
        Object collectionResult = collField.get(resolver);

        // --------------------------------------------------------------------
        // Verify that the result is a List containing the three integers.
        // --------------------------------------------------------------------
        assertTrue("Result should be a List", collectionResult instanceof List);
        List<?> list = (List<?>) collectionResult;
        assertEquals("List size", 3, list.size());
        assertEquals("First element", 1, list.get(0));
        assertEquals("Second element", 2, list.get(1));
        assertEquals("Third element", 3, list.get(2));

        // --------------------------------------------------------------------
        // Reset the internal collection field to null so we can reuse the same
        // resolver instance for the Set test.
        // --------------------------------------------------------------------
        collField.set(resolver, null);

        // --------------------------------------------------------------------
        // Invoke the method for the Set representation.
        // --------------------------------------------------------------------
        traverse.invoke(resolver, setJson);
        collectionResult = collField.get(resolver);

        // --------------------------------------------------------------------
        // Verify that the result is a Set containing the two strings.
        // --------------------------------------------------------------------
        assertTrue("Result should be a Set", collectionResult instanceof Set);
        Set<?> set = (Set<?>) collectionResult;
        assertEquals("Set size", 2, set.size());
        assertTrue("Set contains 'a'", set.contains("a"));
        assertTrue("Set contains 'b'", set.contains("b"));
    }
}
