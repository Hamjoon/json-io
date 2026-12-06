package com.cedarsoftware.io;

import com.cedarsoftware.io.reflect.Injector;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class MapResolver_traverseCollection_3_SDTest {

    @Test
    public void testTraverseCollection() throws Exception {
        // ------------------------------------------------------------
        // Build a JsonObject that represents a simple ArrayList with two
        // integer elements.  The structure mirrors what JsonReader creates
        // when it parses a collection:
        //   {
        //     "$id"    : 1,
        //     "$type"  : "java.util.ArrayList",
        //     "$values": [10, 20]
        //   }
        // ------------------------------------------------------------
        JsonObject json = new JsonObject();
        json.put("$id", 1);
        json.put("$type", "java.util.ArrayList");
        json.put("$values", Arrays.asList(10, 20));

        // ------------------------------------------------------------
        // Prepare the maps that MapResolver uses internally.
        // idToObject – stores objects that have already been materialised.
        // unresolved – stores JsonObjects that could not be resolved at the
        //               moment (not used in this simple test).
        // ------------------------------------------------------------
        Map<Integer, Object> idToObject = new HashMap<>();
        Map<Integer, JsonObject> unresolved = new HashMap<>();

        // ------------------------------------------------------------
        // Create a MapResolver instance.  The real constructor expects
        // ReadOptions, ReferenceTracker and Converter.  For the purpose of
        // this unit test we can supply simple Mockito mocks for those
        // dependencies – the method under test does not interact with them.
        // ------------------------------------------------------------
        ReadOptions readOptions = Mockito.mock(ReadOptions.class);
        ReferenceTracker referenceTracker = Mockito.mock(ReferenceTracker.class);
        Converter converter = Mockito.mock(Converter.class);

        MapResolver resolver = new MapResolver(readOptions, referenceTracker, converter);

        // ------------------------------------------------------------
        // The method under test is protected, so we obtain it via reflection
        // and make it accessible.
        // ------------------------------------------------------------
        Method traverseCollection = MapResolver.class
                .getDeclaredMethod("traverseCollection", JsonObject.class);
        traverseCollection.setAccessible(true);

        // ------------------------------------------------------------
        // Invoke the method.
        // ------------------------------------------------------------
        traverseCollection.invoke(resolver, json);

        // ------------------------------------------------------------
        // Verify that the collection has been created, stored under the
        // supplied $id and contains the expected elements.
        // ------------------------------------------------------------
        assertTrue("idToObject should contain the created collection", idToObject.containsKey(1));
        Object created = idToObject.get(1);
        assertTrue("Created object should be a List", created instanceof java.util.List);
        @SuppressWarnings("unchecked")
        java.util.List<Object> list = (java.util.List<Object>) created;

        // The list must be an ArrayList (the concrete type requested)
        assertEquals("Concrete type should be ArrayList", ArrayList.class, list.getClass());

        // Verify contents
        assertEquals("List size should be 2", 2, list.size());
        assertEquals("First element should be 10", 10, list.get(0));
        assertEquals("Second element should be 20", 20, list.get(1));

        // No unresolved references should have been recorded for this simple case
        assertTrue("Unresolved map should be empty", unresolved.isEmpty());
    }
}
