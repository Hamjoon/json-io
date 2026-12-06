package com.cedarsoftware.io;

import com.cedarsoftware.io.reflect.Injector;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;
import java.lang.reflect.Method;

/**
 * Test for {@link MapResolver#traverseCollection(JsonObject)}.
 */
public class MapResolver_traverseCollection_4_SBDTest {

    @Test
    public void testTraverseCollection() throws Exception {
        // --- Arrange ---------------------------------------------------------

        // Create a JsonObject that will be passed to traverseCollection.
        JsonObject jsonObj = new JsonObject();
        // Items: a String, a Long, a Boolean and a null value.
        jsonObj.setItems(new Object[] { "hello", 123L, Boolean.TRUE, null });

        // --- Create a testable MapResolver ------------------------------------
        MapResolver testResolver = new MapResolver() {
            // createInstance is used to create the collection that will hold the items.
            @Override
            protected Object createInstance(JsonObject j) {
                // For the top‑level JsonObject we create an ArrayList and store it as the target.
                List<Object> list = new ArrayList<>();
                j.setTarget(list);
                return list;
            }

            // The following protected methods are not exercised by this particular test.
            @Override protected void push(JsonObject j) { /* no‑op */ }
            @Override protected void traverseSpecificType(JsonObject j) { /* no‑op */ }
            @Override protected References getReferences() { return null; }
            @Override protected ReadOptions getReadOptions() { return null; }
        };

        // --- Act --------------------------------------------------------------
        // Use reflection to invoke the protected method.
        Method m = MapResolver.class.getDeclaredMethod("traverseCollection", JsonObject.class);
        m.setAccessible(true);
        m.invoke(testResolver, jsonObj);

        // --- Assert -----------------------------------------------------------
        // The target of the JsonObject should now be a populated collection.
        @SuppressWarnings("unchecked")
        List<Object> result = (List<Object>) jsonObj.getTarget();

        assertNotNull("The collection should have been created", result);
        assertEquals("The collection should contain four elements", 4, result.size());
        assertEquals("First element should be the string", "hello", result.get(0));
        assertEquals("Second element should be the Long", 123L, result.get(1));
        assertEquals("Third element should be the Boolean", Boolean.TRUE, result.get(2));
        assertNull("Fourth element should be null", result.get(3));

        // Verify that the JsonObject is marked as finished.
        assertTrue("JsonObject should be marked finished after traversal", jsonObj.isFinished());
    }
}
