package com.cedarsoftware.io;

import com.cedarsoftware.io.reflect.Injector;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class ObjectResolver_traverseCollection_4_SDTest {

    /**
     * Verify that {@code ObjectResolver.traverseCollection(JsonObject)} correctly
     * materialises a JSON representation of a collection into a concrete Java
     * {@code java.util.ArrayList} instance with the expected elements.
     *
     * The test builds a {@code JsonObject} that mimics the internal JSON‑IO
     * representation of a collection (i.e. it contains the "$type" and "$values"
     * keys).  The protected {@code traverseCollection} method is invoked via
     * reflection – this is the only way to call it directly from a test without
     * altering the production code.  After invocation the resolver stores the
     * created collection in its internal {@code objects} map; the test extracts
     * the collection from that map (again via reflection) and asserts that it
     * contains the expected values in the correct order.
     */
    @Test
    public void testTraverseCollection() throws Exception {
        // --------------------------------------------------------------------
        // 1. Build the JsonObject that represents an ArrayList with three ints.
        // --------------------------------------------------------------------
        JsonObject json = new JsonObject();
        json.put("$type", "java.util.ArrayList");
        // "$values" is the key used by json‑io for collection contents.
        json.put("$values", Arrays.asList(10, 20, 30));

        // --------------------------------------------------------------------
        // 2. Create a fresh ObjectResolver instance using the public constructor.
        // --------------------------------------------------------------------
        ReadOptions readOptions = new ReadOptions();          // default options
        ReferenceTracker referenceTracker = new ReferenceTracker(); // default tracker
        Converter converter = new Converter();                // default converter
        ObjectResolver resolver = new ObjectResolver(readOptions, referenceTracker, converter);

        // --------------------------------------------------------------------
        // 3. Invoke the protected traverseCollection method via reflection.
        // --------------------------------------------------------------------
        java.lang.reflect.Method method = ObjectResolver.class
                .getDeclaredMethod("traverseCollection", JsonObject.class);
        method.setAccessible(true);
        method.invoke(resolver, json);

        // --------------------------------------------------------------------
        // 4. The resolver keeps a map called "objects" that maps JsonObject → real
        //    object.  Pull the resolved collection out of that map.
        // --------------------------------------------------------------------
        java.lang.reflect.Field objectsField = ObjectResolver.class
                .getDeclaredField("objects");
        objectsField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<JsonObject, Object> objects = (Map<JsonObject, Object>) objectsField.get(resolver);
        Object resolved = objects.get(json);

        // --------------------------------------------------------------------
        // 5. Verify that the resolved object is an ArrayList with the expected
        //    contents.
        // --------------------------------------------------------------------
        assertTrue("Resolved object should be a List", resolved instanceof List);
        List<?> list = (List<?>) resolved;
        assertEquals("List size should match", 3, list.size());
        assertEquals(Integer.valueOf(10), list.get(0));
        assertEquals(Integer.valueOf(20), list.get(1));
        assertEquals(Integer.valueOf(30), list.get(2));
    }
}
